package smart;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.time.*;
import java.util.*;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.*;
import org.springframework.http.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.bind.annotation.*;

@SpringBootApplication
public class App {
  public static void main(String[] args) {
    SpringApplication.run(App.class, args);
  }

  @Bean
  BCryptPasswordEncoder passwords() {
    return new BCryptPasswordEncoder(12);
  }

  @Bean
  SecretKeySpec key(
      @org.springframework.beans.factory.annotation.Value("${JWT_KEY}") String encoded) {
    byte[] bytes = Base64.getDecoder().decode(encoded);
    if (bytes.length < 32) throw new IllegalArgumentException("Key must contain at least 256 bits");
    return new SecretKeySpec(bytes, "HmacSHA256");
  }

  @Bean
  JwtEncoder encoder(SecretKeySpec key) {
    return new NimbusJwtEncoder(new ImmutableSecret<>(key));
  }

  static JwtDecoder accessDecoder(SecretKeySpec key) {
    var decoder = NimbusJwtDecoder.withSecretKey(key).build();
    decoder.setJwtValidator(new JwtTimestampValidator(Duration.ZERO));
    return decoder;
  }

  @Bean
  SecurityFilterChain security(HttpSecurity http, SecretKeySpec key, JdbcTemplate db)
      throws Exception {
    var decoder = accessDecoder(key);
    return http.csrf(c -> c.disable())
        .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(
            a ->
                a.requestMatchers(
                        "/api/auth/**",
                        "/actuator/health",
                        "/actuator/health/**",
                        "/swagger-ui/**",
                        "/v3/api-docs/**")
                    .permitAll()
                    .requestMatchers("/actuator/**")
                    .denyAll()
                    .anyRequest()
                    .authenticated())
        .oauth2ResourceServer(
            o ->
                o.jwt(
                    j ->
                        j.decoder(
                            raw -> {
                              var jwt = decoder.decode(raw);
                              if (!db.queryForObject(
                                  "select exists(select from sessions where id=? and person=? and expires>now())",
                                  Boolean.class,
                                  UUID.fromString(jwt.getId()),
                                  UUID.fromString(jwt.getSubject())))
                                throw new BadJwtException("Expired session");
                              var request =
                                  org.springframework.web.context.request.RequestContextHolder
                                      .getRequestAttributes();
                              if (request != null)
                                request.setAttribute(
                                    "smart.actor", UUID.fromString(jwt.getSubject()), 0);
                              return jwt;
                            })))
        .build();
  }
}

@RestControllerAdvice
class Errors
    extends org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler {
  record Problem(
      int status, String code, String message, Instant timestamp, String correlationId) {}

  private Problem problem(int status, String message) {
    return new Problem(
        status,
        HttpStatus.valueOf(status).name(),
        message,
        Instant.now(),
        org.slf4j.MDC.get("correlation"));
  }

  @Override
  protected ResponseEntity<Object> handleExceptionInternal(
      Exception ex,
      Object body,
      HttpHeaders headers,
      HttpStatusCode status,
      org.springframework.web.context.request.WebRequest request) {
    return new ResponseEntity<>(
        problem(
            status.value(),
            status.is5xxServerError()
                ? "Service unavailable"
                : "Check the request and account permissions."),
        headers,
        status);
  }

  @ExceptionHandler({
    org.springframework.dao.DataAccessResourceFailureException.class,
    org.springframework.transaction.CannotCreateTransactionException.class
  })
  ResponseEntity<Problem> unavailable() {
    return ResponseEntity.status(503)
        .body(problem(503, "Database unavailable. Retry with the same operation key."));
  }

  @ExceptionHandler({
    javax.imageio.IIOException.class,
    IllegalArgumentException.class,
    ArithmeticException.class,
    org.springframework.dao.DataIntegrityViolationException.class
  })
  ResponseEntity<Problem> invalid() {
    return ResponseEntity.badRequest()
        .body(problem(400, "Check the amounts, participants and account details."));
  }

  @ExceptionHandler(org.springframework.dao.EmptyResultDataAccessException.class)
  ResponseEntity<Problem> missing() {
    return ResponseEntity.status(404).body(problem(404, "Record unavailable."));
  }
}
