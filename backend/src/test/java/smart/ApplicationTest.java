package smart;

import static org.junit.jupiter.api.Assertions.*;

import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.MapPropertySource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;
import tools.jackson.databind.*;

@EnabledIfEnvironmentVariable(named = "TEST_POSTGRES", matches = "true")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ApplicationTest {
  final PostgreSQLContainer pg = new PostgreSQLContainer("postgres:16-alpine").withPassword(uuid());
  final GenericContainer<?> redis = new GenericContainer<>("redis:7-alpine").withExposedPorts(6379);
  final GenericContainer<?> mail =
      new GenericContainer<>("public.ecr.aws/supabase/mailpit:v1.22.3")
          .withExposedPorts(1025, 8025);
  ConfigurableApplicationContext app;
  JdbcTemplate db;
  final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
  final ObjectMapper mapper = new ObjectMapper();
  String root;

  static String uuid() {
    return UUID.randomUUID().toString();
  }

  static String secret() {
    return uuid() + "Xy9";
  }

  @BeforeAll
  void start() {
    pg.start();
    redis.start();
    mail.start();
    Map<String, Object> props = new HashMap<>();
    props.put("spring.datasource.url", pg.getJdbcUrl());
    props.put("spring.datasource.username", pg.getUsername());
    props.put("spring.datasource.password", pg.getPassword());
    props.put("spring.data.redis.host", redis.getHost());
    props.put("spring.data.redis.port", redis.getMappedPort(6379));
    props.put("spring.mail.host", mail.getHost());
    props.put("spring.mail.port", mail.getMappedPort(1025));
    props.put("MAIL_FROM", "noreply@example.test");
    props.put(
        "JWT_KEY", Base64.getEncoder().encodeToString(uuid().getBytes(StandardCharsets.UTF_8)));
    props.put("server.port", 0);
    props.put("server.address", "127.0.0.1");
    props.put("spring.profiles.active", "prod");
    var boot = new SpringApplication(App.class);
    boot.setAdditionalProfiles("prod");
    boot.addInitializers(
        c ->
            c.getEnvironment()
                .getPropertySources()
                .addFirst(new MapPropertySource("isolated", props)));
    app = boot.run();
    root = "http://127.0.0.1:" + app.getEnvironment().getProperty("local.server.port");
    db = app.getBean(JdbcTemplate.class);
  }

  @AfterAll
  void stop() {
    if (app != null) app.close();
    mail.stop();
    redis.stop();
    pg.stop();
  }

  record User(String id, String email, String token, String cookie) {}

  HttpResponse<String> send(User user, String path, Object body, String key) {
    try {
      var r =
          HttpRequest.newBuilder(URI.create(root + path))
              .timeout(Duration.ofSeconds(12))
              .header("Content-Type", "application/json")
              .header("Idempotency-Key", key);
      if (user != null) r.header("Authorization", "Bearer " + user.token);
      if (body != null)
        r.POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body)));
      return client.send(r.build(), HttpResponse.BodyHandlers.ofString());
    } catch (Exception e) {
      throw new IllegalStateException(e);
    }
  }

  JsonNode expect(User u, String path, Object body, int status) {
    var response = send(u, path, body, uuid());
    assertEquals(status, response.statusCode(), path.split("\\?")[0]);
    return response.body().isBlank() || status >= 400
        ? mapper.createObjectNode()
        : mapper.readTree(response.body());
  }

  JsonNode get(User u, String path) {
    return expect(u, path, null, 200);
  }

  JsonNode post(User u, String path, Object body) {
    return expect(u, path, body, 200);
  }

  User register(String password) {
    String email = uuid() + "@example.test";
    var r =
        send(
            null,
            "/api/auth/register",
            Map.of("email", email, "password", password, "confirm", password, "name", "Member"),
            uuid());
    assertEquals(200, r.statusCode());
    JsonNode json = mapper.readTree(r.body());
    return new User(
        json.get("id").asString(),
        email,
        json.get("token").asString(),
        r.headers().firstValue("Set-Cookie").orElseThrow());
  }

  String team(User a, User b) {
    String path = "/api/groups/" + post(a, "/api/groups", Map.of("name", "Trip")).asString();
    if (b != null) {
      post(a, path + "/invite?value=" + b.email, Map.of());
      post(b, path + "/accept", Map.of());
    }
    return path;
  }

  Map<String, Object> bill(User a, User b, long total) {
    return new HashMap<>(
        Map.of(
            "kind",
            "EXPENSE",
            "title",
            "Rail",
            "amount",
            total,
            "payer",
            a.id,
            "category",
            "Travel",
            "mode",
            "EQUAL",
            "weights",
            Map.of(a.id, 1, b.id, 1),
            "date",
            "2026-12-01"));
  }

  long balance(User a, String team) {
    return get(a, team).get("balances").path(a.id).asLong(0);
  }

  @Test
  void writesRollbackAndReplay() throws Exception {
    User a = register(secret()), b = register(secret());
    String path = team(a, b), entries = path + "/entries", key = uuid();
    var bill = bill(a, b, 300);
    bill.put("mode", "EXACT");
    assertEquals(400, send(a, entries, bill, key).statusCode());
    assertEquals(
        0,
        db.queryForObject("select count(*) from requests where token=?::uuid", Integer.class, key));
    bill.put("mode", "EQUAL");
    try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
      var one = pool.submit(() -> send(a, entries, bill, key));
      var two = pool.submit(() -> send(a, entries, bill, key));
      assertEquals(200, one.get().statusCode());
      assertEquals(one.get().body(), two.get().body());
    }
    assertEquals(150, balance(a, path));
    assertEquals(404, send(a, entries, bill(a, b, 301), key).statusCode());
    assertEquals(300, get(a, "/api/spending").get(0).get("total").asLong());
    assertEquals(300, get(a, "/api/spending").get(0).get("total").asLong());
    var revised = bill(a, b, 500);
    revised.put("source", mapper.readTree(send(a, entries, bill, key).body()).asString());
    String changed = post(a, entries, revised).asString();
    assertEquals(250, balance(a, path));
    assertEquals(500, get(a, "/api/spending").get(0).get("total").asLong());
    var page =
        get(
            a,
            "/api/history/expenses?team="
                + path.substring(12)
                + "&q=rail&sort=Largest&size=1&category=Travel&start=2026-01-01&end=2026-12-31");
    assertEquals(1, page.get("total").asInt());
    post(a, entries, Map.of("kind", "VOID", "source", changed));
    assertEquals(0, balance(a, path));
  }

  @Test
  void stateTransitions() {
    User a = register(secret()), b = register(secret());
    String path = team(a, b), entries = path + "/entries";
    post(a, entries, bill(a, b, 1000));
    var payment =
        Map.of("kind", "REQUEST", "title", "Cash", "amount", 500, "payer", b.id, "receiver", a.id);
    for (String action : List.of("REJECT", "CANCEL", "CONFIRM")) {
      var request = post(b, entries, payment).asString();
      var decision = Map.of("kind", action, "source", request);
      assertEquals(500, balance(a, path));
      expect(action.equals("CANCEL") ? a : b, entries, decision, 400);
      post(action.equals("CANCEL") ? b : a, entries, decision);
      expect(a, entries, decision, 404);
    }
    assertEquals(0, balance(a, path));
    expect(b, entries, payment, 400);
    get(a, path + "?exact=true");
  }

  @Test
  void rolesAndInvitations() {
    User a = register(secret()), b = register(secret());
    String path = team(a, null);
    expect(b, path, null, 404);
    post(a, path + "/invite?value=" + b.email, Map.of());
    post(b, path + "/decline", Map.of());
    post(a, path + "/invite?value=" + b.email, Map.of());
    post(b, path + "/accept", Map.of());
    expect(b, path + "/archive", Map.of(), 403);
    post(a, path + "/rename?value=Holiday", Map.of());
    post(a, path + "/promote?value=" + b.id, Map.of());
    post(a, path + "/remove?value=" + b.id, Map.of());
    expect(b, path, null, 404);
    post(a, path + "/archive", Map.of());
    expect(a, path + "/rename?value=Closed", Map.of(), 404);
  }

  @Test
  void privateCategoriesAndNotifications() {
    var a = register(secret());
    var b = register(secret());
    String cat =
        post(a, "/api/categories", Map.of("name", "Commute", "archived", false)).asString();
    expect(b, "/api/categories/" + cat, Map.of("name", "Public", "archived", false), 400);
    assertEquals(0, get(b, "/api/categories").size());
    for (String kind : List.of("BUDGET", "SPEND")) {
      post(
          a,
          "/api/personal",
          Map.of(
              "title",
              "Bus",
              "amount",
              100,
              "date",
              "2026-12-01",
              "category",
              "Commute",
              "categoryId",
              cat,
              "kind",
              kind));
    }
    post(a, "/api/categories/" + cat, Map.of("name", "Transit", "archived", true));
    assertEquals("Transit", get(a, "/api/personal").get(0).get("category").asString());
    assertEquals(0, get(b, "/api/personal").size());
    assertEquals(
        2, get(a, "/api/history/private?category=Transit&size=1&page=1").get("total").asInt());
    var inbox = get(a, "/api/history/alerts").get("rows");
    assertEquals(2, inbox.size());
    post(a, "/api/alerts/" + inbox.get(0).get("id").asString() + "/read", Map.of());
    post(a, "/api/alerts/read", Map.of());
    assertTrue(get(a, "/api/groups").get("alerts").get(0).get("seen").asBoolean());
    expect(a, "/api/history/private?size=999", null, 400);
  }

  JsonNode mailbox(String path) throws Exception {
    var request =
        HttpRequest.newBuilder(
                URI.create(
                    "http://"
                        + mail.getHost()
                        + ":"
                        + mail.getMappedPort(8025)
                        + "/api/v1/"
                        + path))
            .GET()
            .build();
    return mapper.readTree(client.send(request, HttpResponse.BodyHandlers.ofString()).body());
  }

  @Test
  void localResetAndAudit() throws Exception {
    String old = secret(), fresh = secret();
    var a = register(old);
    assertTrue(
        a.cookie.contains("Secure")
            && a.cookie.contains("HttpOnly")
            && a.cookie.contains("SameSite=Strict"));
    assertTrue(get(null, "/api/auth/recovery").asBoolean());
    post(null, "/api/auth/forgot", Map.of("email", "absent@example.test"));
    post(null, "/api/auth/forgot", Map.of("email", a.email));
    JsonNode messages = mailbox("messages");
    for (int i = 0; i < 20 && messages.get("total").asInt() == 0; i++) {
      Thread.sleep(100);
      messages = mailbox("messages");
    }
    assertEquals(1, messages.get("total").asInt());
    String mid = messages.get("messages").get(0).get("ID").asString();
    String body = mailbox("message/" + mid).get("Text").asString().trim();
    var reset =
        Map.of("token", body.substring(body.lastIndexOf('\n') + 1).trim(), "password", fresh);
    post(null, "/api/auth/reset", reset);
    expect(null, "/api/auth/reset", reset, 404);
    expect(a, "/api/groups", null, 401);
    expect(null, "/api/auth/login", Map.of("email", a.email, "password", old), 401);
    post(null, "/api/auth/login", Map.of("email", a.email, "password", fresh));
    assertEquals(
        1,
        db.queryForObject(
            "select count(*) from security_events where actor=?::uuid and action='reset' and status=200",
            Integer.class,
            a.id));
  }

  HttpResponse<String> rotate(String cookie, String action) throws Exception {
    var req =
        HttpRequest.newBuilder(URI.create(root + "/api/auth/" + action))
            .POST(HttpRequest.BodyPublishers.noBody())
            .header("Cookie", cookie.split(";")[0])
            .header("X-Smart", "1")
            .build();
    return client.send(req, HttpResponse.BodyHandlers.ofString());
  }

  @Test
  void sessionFamilyAndRestrictedEndpoints() throws Exception {
    var a = register(secret());
    assertEquals(200, send(null, "/actuator/health", null, uuid()).statusCode());
    assertEquals(403, send(a, "/actuator/env", null, uuid()).statusCode());
    assertNotEquals(200, send(a, "/v3/api-docs", null, uuid()).statusCode());
    var rotated = rotate(a.cookie, "refresh");
    assertEquals(200, rotated.statusCode());
    assertEquals(401, rotate(a.cookie, "refresh").statusCode());
    assertEquals(
        401,
        rotate(rotated.headers().firstValue("Set-Cookie").orElseThrow(), "refresh").statusCode());
    assertTrue(
        db.queryForObject(
            "select exists(select from security_events where action='refresh_reuse')",
            Boolean.class));
    var b = register(secret());
    assertEquals(200, rotate(b.cookie, "logout").statusCode());
    expect(b, "/api/groups", null, 401);
  }

  @Test
  void passwordChangeAndRevocation() {
    String password = secret();
    var a = register(password);
    post(a, "/api/profile", Map.of("name", "Renamed", "notifications", false));
    post(a, "/api/password", Map.of("current", password, "password", secret()));
    expect(a, "/api/groups", null, 401);
    var b = register(secret());
    post(b, "/api/revoke", Map.of());
    expect(b, "/api/groups", null, 401);
  }

  @Test
  void receiptAuthorizationAndPreview() throws Exception {
    var a = register(secret());
    var b = register(secret());
    String path = team(a, b);
    var preview =
        post(
            a,
            path + "/preview",
            Map.of("mode", "PERCENT", "amount", 400, "weights", Map.of(a.id, 2500, b.id, 7500)));
    assertEquals(300, preview.get(b.id).asLong());
    String url = path + "/receipts/" + post(a, path + "/entries", bill(a, b, 400)).asString();
    var out = new java.io.ByteArrayOutputStream();
    out.write(
        "--split\r\nContent-Disposition: form-data; name=\"file\"; filename=\"sample.jpg\"\r\nContent-Type: image/jpeg\r\n\r\n"
            .getBytes());
    javax.imageio.ImageIO.write(new java.awt.image.BufferedImage(10, 10, 1), "jpg", out);
    out.write("\r\n--split--\r\n".getBytes());
    for (User actor : List.of(b, a)) {
      var req =
          HttpRequest.newBuilder(URI.create(root + url))
              .POST(HttpRequest.BodyPublishers.ofByteArray(out.toByteArray()))
              .header("Authorization", "Bearer " + actor.token)
              .header("Content-Type", "multipart/form-data; boundary=split")
              .build();
      assertEquals(
          actor == a ? 200 : 400,
          client.send(req, HttpResponse.BodyHandlers.discarding()).statusCode());
    }
    assertEquals(
        "image/jpeg",
        send(b, url, null, uuid()).headers().firstValue("Content-Type").orElseThrow());
  }
}
