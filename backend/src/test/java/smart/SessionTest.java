package smart;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import javax.crypto.KeyGenerator;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;

class SessionTest {
  @Test
  void signedExpiredTokenRejectedWithoutGrace() throws Exception {
    var key =
        new SecretKeySpec(
            KeyGenerator.getInstance("HmacSHA256").generateKey().getEncoded(), "HmacSHA256");
    var now = Instant.now();
    var encoder = new App().encoder(key);
    var decoder = App.accessDecoder(key);
    for (long seconds : new long[] {-1, 900}) {
      var claims =
          JwtClaimsSet.builder()
              .subject("test")
              .issuedAt(now.minusSeconds(60))
              .expiresAt(now.plusSeconds(seconds))
              .build();
      var token =
          encoder
              .encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
              .getTokenValue();
      if (seconds < 0) assertThrows(JwtValidationException.class, () -> decoder.decode(token));
      else assertEquals("test", decoder.decode(token).getSubject());
    }
  }
}
