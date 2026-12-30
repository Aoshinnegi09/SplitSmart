package smart;

import static smart.Auth.*;
import static smart.Money.*;

import java.time.LocalDate;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.*;
import org.springframework.web.bind.annotation.*;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@RestController
@RequestMapping("/api/groups/{team}")
class Ledger {
  final Groups groups;
  final JdbcTemplate db;
  final ObjectMapper json;

  Ledger(Groups groups, JdbcTemplate db, ObjectMapper json) {
    this.groups = groups;
    this.db = db;
    this.json = json;
  }

  enum Kind {
    EXPENSE,
    VOID,
    REQUEST,
    CONFIRM,
    REJECT,
    CANCEL
  }

  record Entry(
      Kind kind,
      String title,
      String category,
      LocalDate date,
      Long amount,
      UUID payer,
      Map<UUID, Long> weights,
      Mode mode,
      UUID receiver,
      UUID source,
      String notes) {
    Entry {
      if (amount == null) amount = 0L;
    }
  }

  List<Edge> history(UUID team) {
    return db.query(
        "select debtor,creditor,amount from transfers join events on event=id where team=? order by created,debtor,creditor",
        (r, i) -> new Edge(r.getObject(1, UUID.class), r.getObject(2, UUID.class), r.getLong(3)),
        team);
  }

  @GetMapping
  @Transactional(isolation = Isolation.REPEATABLE_READ, readOnly = true)
  Object read(
      @AuthenticationPrincipal Jwt jwt,
      @PathVariable UUID team,
      @RequestParam(defaultValue = "false") boolean exact) {
    groups.access(team, user(jwt), false);
    var edges = history(team);
    var b = balances(edges);
    var totals = new TreeMap<UUID, Long>();
    db.query(
        "select person,sum(delta) from postings join events on event=id where team=? group by person",
        r -> {
          totals.put(r.getObject(1, UUID.class), r.getLong(2));
        },
        team);
    boolean consistent = b.equals(totals);
    io.micrometer.core.instrument.Metrics.counter(
            "smart.reconciliation", "result", consistent ? "ok" : "mismatch")
        .increment();
    if (!consistent) throw new IllegalStateException("Ledger mismatch");
    return Map.of(
        "members",
        db.queryForList(
            "select a.id,name,role from members m join account a on a.id=m.person where team=? and role<>'INVITED'",
            team),
        "events",
        db.queryForList(
            "select e.id,actor,kind,body::text as body,created,outcome,exists(select from receipts where event=e.id) as receipt from events e left join resolutions on source=e.id where team=? order by created desc",
            team),
        "balances",
        b,
        "plan",
        io.micrometer.core.instrument.Metrics.timer(
                "smart.planning", "mode", exact ? "bounded" : "greedy")
            .record(() -> Optimizer.plan(edges, exact)));
  }

  void allowed(UUID team, UUID from, UUID to, long amount) {
    var b = balances(history(team));
    require(
        amount > 0
            && amount <= 100_000_000_000L
            && b.getOrDefault(from, 0L) <= -amount
            && b.getOrDefault(to, 0L) >= amount);
  }

  @GetMapping("/receipts/{id}")
  @Transactional(readOnly = true)
  org.springframework.http.ResponseEntity<byte[]> receipt(
      @AuthenticationPrincipal Jwt jwt, @PathVariable UUID team, @PathVariable UUID id) {
    groups.access(team, user(jwt), false);
    byte[] image =
        db.queryForObject(
            "select image from receipts join events on event=id where event=? and team=?",
            byte[].class,
            id,
            team);
    return org.springframework.http.ResponseEntity.ok()
        .header("Content-Type", "image/jpeg")
        .header("Cache-Control", "private, no-store")
        .body(image);
  }

  @PostMapping("/receipts/{id}")
  @Transactional(rollbackFor = Exception.class)
  void attach(
      @AuthenticationPrincipal Jwt jwt,
      @PathVariable UUID team,
      @PathVariable UUID id,
      @RequestParam org.springframework.web.multipart.MultipartFile file)
      throws java.io.IOException {
    groups.access(team, user(jwt), true);
    require(
        file.getSize() > 0
            && file.getSize() <= 1048576
            && "image/jpeg".equals(file.getContentType()));
    require(
        db.queryForObject(
            "select exists(select from events where id=? and team=? and actor=? and kind='EXPENSE' and not exists(select from resolutions where source=?))",
            Boolean.class,
            id,
            team,
            user(jwt),
            id));
    try (var stream = new javax.imageio.stream.MemoryCacheImageInputStream(file.getInputStream())) {
      var reader = javax.imageio.ImageIO.getImageReadersByFormatName("JPEG").next();
      try {
        reader.setInput(stream);
        require((long) reader.getWidth(0) * reader.getHeight(0) <= 6000000);
        var out = new java.io.ByteArrayOutputStream();
        javax.imageio.ImageIO.write(reader.read(0), "jpeg", out);
        require(out.size() <= 1048576);
        db.update("insert into receipts values(?,'image/jpeg',?)", id, out.toByteArray());
        groups.log(team, user(jwt), "RECEIPT", id.toString());
      } finally {
        reader.dispose();
      }
    }
  }

  @PostMapping("/entries")
  @Transactional(rollbackFor = Exception.class)
  UUID post(
      @AuthenticationPrincipal Jwt jwt,
      @PathVariable UUID team,
      @RequestHeader("Idempotency-Key") UUID key,
      @RequestBody Entry entry)
      throws JacksonException {
    UUID me = user(jwt), id = UUID.randomUUID();
    String role = groups.access(team, me, true);
    String payload = digest(team + json.writeValueAsString(entry));
    if (db.update(
            "insert into requests values(?,?,?,?) on conflict do nothing", me, key, payload, id)
        == 0)
      return db.queryForObject(
          "select result from requests where actor=? and token=? and payload=?",
          UUID.class,
          me,
          key,
          payload);
    require(entry.kind != null && (entry.notes == null || entry.notes.length() <= 500));
    var edges = new ArrayList<Edge>();
    Object body;
    boolean resolving = false;
    switch (entry.kind) {
      case EXPENSE -> {
        require(
            entry.title != null
                && !entry.title.isBlank()
                && entry.title.length() <= 100
                && entry.date != null
                && entry.category != null
                && !entry.category.isBlank()
                && entry.category.length() <= 50
                && entry.payer != null);
        var shares = split(entry.amount, entry.mode, entry.weights);
        var active =
            db.queryForList(
                "select person from members where team=? and role in ('OWNER','ADMIN','MEMBER')",
                UUID.class,
                team);
        require(active.contains(entry.payer) && active.containsAll(shares.keySet()));
        shares.forEach(
            (person, amount) -> {
              if (!person.equals(entry.payer) && amount > 0)
                edges.add(new Edge(person, entry.payer, amount));
            });
        if (entry.source != null) {
          resolving = true;
          UUID creator =
              db.queryForObject(
                  "select actor from events where team=? and id=? and kind='EXPENSE' and not exists(select from resolutions where source=events.id)",
                  UUID.class,
                  team,
                  entry.source);
          require(creator.equals(me) || !role.equals("MEMBER"));
          var old =
              json.readValue(
                  db.queryForObject(
                      "select (body->'entry')::text from events where id=?",
                      String.class,
                      entry.source),
                  Entry.class);
          require(active.contains(old.payer) && active.containsAll(old.weights.keySet()));
          // A revision event may itself include a reversal. Undo only its active shares.
          split(old.amount, old.mode, old.weights)
              .forEach(
                  (person, amount) -> {
                    if (!person.equals(old.payer) && amount > 0)
                      edges.add(new Edge(old.payer, person, amount));
                  });
        }
        body = Map.of("entry", entry, "shares", shares);
      }
      case REQUEST -> {
        require(
            me.equals(entry.payer)
                && entry.receiver != null
                && entry.title != null
                && Set.of("Cash", "UPI", "Bank transfer", "Other").contains(entry.title));
        allowed(team, me, entry.receiver, entry.amount);
        require(
            db.queryForList("select id from pending where team=? and actor=?", team, me).isEmpty());
        body = entry;
      }
      default -> {
        resolving = true;
        require(entry.source != null);
        var row =
            db.queryForMap(
                "select actor,kind,body::text as body from events where id=? and team=? and not exists(select from resolutions where source=events.id)",
                entry.source,
                team);
        if (entry.kind == Kind.VOID) {
          require(
              "EXPENSE".equals(row.get("kind"))
                  && (me.equals(row.get("actor")) || !role.equals("MEMBER")));
          var old =
              json.treeToValue(json.readTree((String) row.get("body")).get("entry"), Entry.class);
          split(old.amount, old.mode, old.weights)
              .forEach(
                  (person, amount) -> {
                    if (!person.equals(old.payer) && amount > 0)
                      edges.add(new Edge(old.payer, person, amount));
                  });
          var active =
              new HashSet<>(
                  db.queryForList(
                      "select person from members where team=? and role in ('OWNER','ADMIN','MEMBER')",
                      UUID.class,
                      team));
          require(
              edges.stream().allMatch(e -> active.contains(e.from()) && active.contains(e.to())));
        } else {
          require("REQUEST".equals(row.get("kind")));
          var original = json.readValue((String) row.get("body"), Entry.class);
          require(me.equals(entry.kind == Kind.CANCEL ? original.payer : original.receiver));
          if (entry.kind == Kind.CONFIRM) {
            allowed(team, original.payer, me, original.amount);
            edges.add(new Edge(me, original.payer, original.amount));
          }
        }
        body = Map.of("source", entry.source);
      }
    }
    db.update(
        "insert into events values(?,?,?,?,?::jsonb)",
        id,
        team,
        me,
        entry.kind.name(),
        json.writeValueAsString(body));
    if (resolving) db.update("insert into resolutions values(?,?)", entry.source, id);
    var netEdges = net(edges);
    db.batchUpdate(
        "insert into transfers values(?,?,?,?)",
        netEdges.stream()
            .map(edge -> new Object[] {id, edge.from(), edge.to(), edge.amount()})
            .toList());
    db.batchUpdate(
        "insert into postings values(?,?,?)",
        balances(netEdges).entrySet().stream()
            .map(value -> new Object[] {id, value.getKey(), value.getValue()})
            .toList());
    groups.notifyMembers(team, entry.kind.name());
    return id;
  }
}
