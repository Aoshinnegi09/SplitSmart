package flow;

import java.util.*;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.core.*;

@SpringBootApplication
public class FeatureFlow {
    public static void main(String[] args) {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        SpringApplication.run(FeatureFlow.class, args);
    }

    @Bean SecretKey signingKey() {
        byte[] key = new byte[32];
        new java.security.SecureRandom().nextBytes(key);
        return new SecretKeySpec(key,"HmacSHA256");
    }

    @Bean JwtDecoder decoder(SecretKey key, JdbcTemplate db) {
        var decoder = NimbusJwtDecoder.withSecretKey(key).build();
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<Jwt>(
            JwtValidators.createDefaultWithIssuer("featureflow"),
            new JwtTimestampValidator(java.time.Duration.ZERO),
            jwt -> Boolean.TRUE.equals(db.queryForObject(
                "select exists(select from sessions where id=? and account_id=? and expires_at>now())",
                Boolean.class, UUID.fromString(jwt.getId()), UUID.fromString(jwt.getSubject())))
                ? OAuth2TokenValidatorResult.success()
                : OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token"))));
        return decoder;
    }

    @Bean SecurityFilterChain security(HttpSecurity http, JwtDecoder decoder) throws Exception {
        // Only explicit bearer headers and JSON bodies carry credentials. No cookies.
        return http.sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .csrf(c -> c.ignoringRequestMatchers("/api/**"))
            .authorizeHttpRequests(a -> a
                .dispatcherTypeMatchers(jakarta.servlet.DispatcherType.ERROR).permitAll()
                .requestMatchers("/actuator/health","/api/sdk/snapshot","/api/v1/sdk/snapshot","/api/sdk/batch","/api/sdk/convert","/api/auth/register","/api/auth/login","/api/auth/refresh",
                    "/api/v1/auth/register","/api/v1/auth/login","/api/v1/auth/refresh","/api/v1/sdk/batch","/api/v1/sdk/convert").permitAll()
                .requestMatchers("/api/**").authenticated().anyRequest().denyAll())
            .oauth2ResourceServer(o -> o.jwt(j -> j.decoder(decoder))).build();
    }
}


