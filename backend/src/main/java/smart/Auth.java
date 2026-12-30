package smart;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.time.*;
import java.util.*;
import org.springframework.http.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
@Transactional
class Auth {
  private final JdbcTemplate db;
  private final BCryptPasswordEncoder hash;
  private final JwtEncoder jwt;
  private final String dummy;

  Auth(JdbcTemplate db, BCryptPasswordEncoder hash, JwtEncoder jwt) {
    this.db = db;
    this.hash = hash;
    this.jwt = jwt;
    dummy = hash.encode(UUID.randomUUID().toString());
  }

  record Credentials(
      @Email @NotBlank @Size(max = 250) String email,
      @NotBlank @Size(min = 10, max = 72) String password,
      @Size(max = 80) String name,
      String confirm) {}

  static void require(boolean valid) {
    if (!valid) throw new IllegalArgumentException();
  }

  static String digest(String value) {
    try {
      return HexFormat.of()
          .formatHex(
              MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException(e);
    }
  }

  static UUID user(Jwt principal) {
    return UUID.fromString(principal.getSubject());
  }

  @PostMapping("/auth/{action:login|register}")
  ResponseEntity<?> enter(@PathVariable String action, @Valid @RequestBody Credentials c) {
    String email = c.email.strip().toLowerCase(Locale.ROOT);
    require(c.password.getBytes(StandardCharsets.UTF_8).length <= 72);
    UUID id = UUID.randomUUID();
    if (action.equals("register")) {
      require(
          c.name != null
              && !c.name.isBlank()
              && c.password.equals(c.confirm)
              && c.password.matches("(?=.*[A-Z])(?=.*[a-z])(?=.*[0-9]).+"));
      db.update(
          "insert into account values(?,?,?,?)",
          id,
          email,
          c.name.strip(),
          hash.encode(c.password));
    } else {
      var rows = db.queryForList("select id,password from account where email=?", email);
      if (!hash.matches(
              c.password, rows.isEmpty() ? dummy : (String) rows.getFirst().get("password"))
          || rows.isEmpty()) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
      id = (UUID) rows.getFirst().get("id");
    }
    return issue(id, UUID.randomUUID());
  }

  private ResponseEntity<?> issue(UUID person, UUID family) {
    RequestContext.actor(person);
    UUID id = UUID.randomUUID();
    String refresh = UUID.randomUUID().toString() + UUID.randomUUID();
    db.update(
        "insert into sessions values(?,?,?,now()+interval '7 days',?)",
        id,
        person,
        digest(refresh),
        family);
    var now = Instant.now();
    var claims =
        JwtClaimsSet.builder()
            .subject(person.toString())
            .id(id.toString())
            .issuedAt(now)
            .expiresAt(now.plusSeconds(900))
            .build();
    var token =
        jwt.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims));
    return ResponseEntity.ok()
        .header("Set-Cookie", cookie(refresh, 604800))
        .body(Map.of("token", token.getTokenValue(), "id", person));
  }

  private String cookie(String value, int age) {
    return ResponseCookie.from("refresh", value)
        .path("/api/auth")
        .sameSite("Strict")
        .httpOnly(true)
        .secure(!"local".equals(System.getenv("APP_MODE")))
        .maxAge(age)
        .build()
        .toString();
  }

  @PostMapping(value = "/auth/{action:refresh|logout}", headers = "X-Smart=1")
  ResponseEntity<?> rotate(
      @CookieValue(defaultValue = "") String refresh, @PathVariable String action) {
    String hash = digest(refresh);
    db.update("delete from spent_refresh where expires<=now()");
    var ids =
        db.queryForList(
            "delete from sessions where digest=? and expires>now() returning person,family", hash);
    if (!ids.isEmpty()) RequestContext.actor((UUID) ids.getFirst().get("person"));
    if (action.equals("logout"))
      return ResponseEntity.ok().header("Set-Cookie", cookie("", 0)).body(Map.of());
    if (ids.isEmpty()) {
      if (!refresh.isBlank()
          && db.queryForObject(
              "select exists(select from spent_refresh where digest=?)", Boolean.class, hash)) {
        org.springframework.web.context.request.RequestContextHolder.currentRequestAttributes()
            .setAttribute("smart.replay", true, 0);
      }
      db.update(
          "delete from sessions where family in (select family from spent_refresh where digest=?)",
          hash);
      return ResponseEntity.status(401).build();
    }
    UUID family = (UUID) ids.getFirst().get("family");
    db.update("insert into spent_refresh values(?,?,now()+interval '7 days')", hash, family);
    return issue((UUID) ids.getFirst().get("person"), family);
  }

  @PostMapping("/revoke")
  void revoke(@AuthenticationPrincipal Jwt principal) {
    db.update("delete from sessions where person=?", user(principal));
  }
}
