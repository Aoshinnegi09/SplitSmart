package flow;

import java.util.*;
import java.time.Instant;
import java.security.*;
import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@RestController
@RequestMapping({"/api/auth","/api/v1/auth"})
@Transactional
class Identity {
    private final JdbcTemplate db;
    private final StringRedisTemplate redis;
    private final SecretKey key;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);
    private final String dummy = encoder.encode(UUID.randomUUID().toString());

    Identity(JdbcTemplate db, StringRedisTemplate redis, SecretKey key) {
        this.db=db;
        this.redis=redis;
        this.key=key;
    }

    record Credentials(@Email @NotBlank @Size(max=254) String email,
                       @NotBlank @Size(min=12,max=72) String password) {
        @Override public String toString(){return "[credentials]";}
    }
    record Refresh(@NotNull @Size(min=43,max=43) String refresh) {
        @Override public String toString(){return "[refresh]";}
    }

    private void limit(HttpServletRequest request) {
        String bucket="flow:auth:"+request.getRemoteAddr()+":"+Instant.now().getEpochSecond()/60;
        if (!Boolean.TRUE.equals(redis.opsForValue().setIfAbsent(bucket,"1",java.time.Duration.ofMinutes(2)))
                && redis.opsForValue().increment(bucket)>12)
            throw new ResponseStatusException(TOO_MANY_REQUESTS);
    }

    @PostMapping({"/login","/register"})
    Map<String,String> authenticate(@Valid @RequestBody Credentials body, HttpServletRequest request) {
        limit(request);
        String email=body.email.strip().toLowerCase(Locale.ROOT);
        if(body.password.getBytes(StandardCharsets.UTF_8).length>72) throw new ResponseStatusException(BAD_REQUEST);
        UUID account;
        if(request.getServletPath().endsWith("/register")) {
            account=UUID.randomUUID();
            if(db.update("insert into accounts(id,email,password_hash) values(?,?,?) on conflict do nothing",
                account,email,encoder.encode(body.password))==0) throw new ResponseStatusException(CONFLICT);
        } else {
            var rows=db.queryForList("select id,password_hash from accounts where email=?",email);
            String hash=rows.isEmpty()?dummy:(String)rows.getFirst().get("password_hash");
            if(!encoder.matches(body.password,hash)||rows.isEmpty()) throw new ResponseStatusException(UNAUTHORIZED);
            account=(UUID)rows.getFirst().get("id");
        }
        return issue(account,Instant.now().plusSeconds(86400),UUID.randomUUID());
    }

    static byte[] digest(String token) {
        try {return MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));}
        catch(NoSuchAlgorithmException e){throw new IllegalStateException(e);}
    }

    private Map<String,String> issue(UUID account, Instant expiry,UUID family) {
        var id=UUID.randomUUID();
        byte[] bytes=new byte[32];
        new SecureRandom().nextBytes(bytes);
        String refresh=Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        db.update("insert into sessions values(?,?,?,?,?)",id,account,digest(refresh),java.sql.Timestamp.from(expiry),family);
        var now=Instant.now();
        var claims=new JWTClaimsSet.Builder().issuer("featureflow").subject(account.toString())
            .jwtID(id.toString()).issueTime(Date.from(now)).expirationTime(Date.from(now.plusSeconds(300))).build();
        var jwt=new SignedJWT(new JWSHeader(JWSAlgorithm.HS256),claims);
        try {jwt.sign(new MACSigner(key.getEncoded()));}
        catch(JOSEException e){throw new IllegalStateException(e);}
        return Map.of("access",jwt.serialize(),"refresh",refresh);
    }

    @org.springframework.scheduling.annotation.Scheduled(fixedDelay=3600000)
    public void expire(){
        db.update("delete from sessions where id in (select id from sessions where expires_at<=now() limit 1000)");
        db.update("delete from consumed_refresh where digest in (select digest from consumed_refresh where expiry<=now() limit 1000)");
    }

    @Transactional(noRollbackFor=ResponseStatusException.class)
    @PostMapping("/refresh")
    Map<String,String> rotate(@Valid @RequestBody Refresh body,HttpServletRequest request) {
        limit(request);
        var rows=db.queryForList("delete from sessions where refresh_hash=? and expires_at>now() returning account_id,expires_at,family",digest(body.refresh));
        if(rows.isEmpty()){
            db.update("delete from sessions where family=(select family from consumed_refresh where digest=?)",digest(body.refresh));
            throw new ResponseStatusException(UNAUTHORIZED);
        }
        var row=rows.getFirst();
        UUID family=(UUID)row.get("family");
        db.update("insert into consumed_refresh values(?,?,?)",digest(body.refresh),family,row.get("expires_at"));
        return issue((UUID)row.get("account_id"),((java.sql.Timestamp)row.get("expires_at")).toInstant(),family);
    }

    @PostMapping("/logout")
    void logout(@AuthenticationPrincipal Jwt jwt) {
        db.update("delete from sessions where id=?",UUID.fromString(jwt.getId()));
    }
}
