package smart;

import static smart.Auth.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.*;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.*;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@Transactional
class Account {
  @org.springframework.beans.factory.annotation.Value("${MAIL_FROM:}")
  String sender;

  private final JdbcTemplate db;
  private final BCryptPasswordEncoder hash;
  private final ObjectProvider<JavaMailSender> mail;

  Account(JdbcTemplate db, BCryptPasswordEncoder hash, ObjectProvider<JavaMailSender> mail) {
    this.db = db;
    this.hash = hash;
    this.mail = mail;
  }

  record Profile(@NotBlank @Size(max = 80) String name, boolean notifications) {}

  record Reset(@NotBlank @Email String email) {}

  record Password(
      String token, String current, @NotBlank @Size(min = 10, max = 72) String password) {}

  @PostMapping("/profile")
  void profile(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody Profile p) {
    db.update(
        "update account set name=?,notifications=? where id=?", p.name, p.notifications, user(jwt));
  }

  @GetMapping("/auth/recovery")
  boolean recovery() {
    return mail.getIfAvailable() != null && !sender.isBlank();
  }

  @PostMapping("/auth/forgot")
  void forgot(@Valid @RequestBody Reset reset) {
    if (!recovery()) throw new IllegalStateException();
    String email = reset.email.toLowerCase(Locale.ROOT);
    var people = db.queryForList("select id from account where email=?", UUID.class, email);
    if (people.isEmpty()) return;
    String code = UUID.randomUUID().toString() + UUID.randomUUID();
    db.update(
        "insert into recovery values(?,?,now()+interval '15 minutes') on conflict(person) do update set token=excluded.token,expires=excluded.expires",
        people.getFirst(),
        digest(code));
    var msg = new SimpleMailMessage();
    msg.setFrom(sender);
    msg.setTo(email);
    msg.setSubject("SplitSmart password reset");
    msg.setText(
        "Enter this one-time code in SplitSmart within 15 minutes. Ignore this email if you did not request it.\n"
            + code);
    try {
      mail.getObject().send(msg);
    } catch (MailException ignored) {
      db.update("delete from recovery where person=?", people.getFirst());
    }
  }

  @PostMapping("/auth/reset")
  void reset(@Valid @RequestBody Password p) {
    require(p.token != null);
    UUID id =
        db.queryForObject(
            "delete from recovery where token=? and expires>now() returning person",
            UUID.class,
            digest(p.token));
    RequestContext.actor(id);
    update(id, p.password);
  }

  @PostMapping("/password")
  void change(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody Password p) {
    UUID id = user(jwt);
    require(
        p.current != null
            && hash.matches(
                p.current,
                db.queryForObject(
                    "select password from account where id=? for update", String.class, id)));
    update(id, p.password);
  }

  private void update(UUID id, String password) {
    require(
        password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length <= 72
            && password.matches("(?=.*[A-Z])(?=.*[a-z])(?=.*[0-9]).+"));
    db.update("update account set password=? where id=?", hash.encode(password), id);
    db.update("delete from recovery where person=?", id);
    db.update("delete from sessions where person=?", id);
  }
}
