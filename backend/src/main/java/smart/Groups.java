package smart;

import static smart.Auth.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/groups")
@Transactional
class Groups {
  final JdbcTemplate db;

  Groups(JdbcTemplate db) {
    this.db = db;
  }

  @GetMapping
  Object list(
      @AuthenticationPrincipal Jwt jwt, @RequestParam(defaultValue = "false") boolean compact) {
    return Map.of(
        "profile",
        db.queryForMap("select name,email,notifications from account where id=?", user(jwt)),
        "teams",
        db.queryForList(
            "select t.*,role from teams t join members m on m.team=t.id where person=? and role<>'LEFT' order by name",
            user(jwt)),
        "unread",
        db.queryForObject(
            "select count(*) from alerts where person=? and not seen", Long.class, user(jwt)),
        "alerts",
        compact
            ? List.of()
            : db.queryForList(
                "select * from alerts where person=? order by created desc", user(jwt)));
  }

  record SplitPreview(long amount, Money.Mode mode, Map<UUID, Long> weights) {}

  @PostMapping("/{team}/preview")
  Object preview(
      @AuthenticationPrincipal Jwt jwt,
      @PathVariable UUID team,
      @RequestBody SplitPreview request) {
    access(team, user(jwt), false);
    var result = Money.split(request.amount, request.mode, request.weights);
    require(
        db.queryForList(
                "select person from members where team=? and role in ('OWNER','ADMIN','MEMBER')",
                UUID.class,
                team)
            .containsAll(result.keySet()));
    return result;
  }

  record Name(
      @NotBlank @Size(max = 80) String name,
      String currency,
      @Size(max = 300) String description,
      String icon) {}

  @PostMapping
  UUID create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody Name form) {
    UUID id = UUID.randomUUID();
    String currency = Objects.requireNonNullElse(form.currency, "INR");
    String icon = Objects.requireNonNullElse(form.icon, "Users");
    require(
        Set.of("INR", "USD", "EUR").contains(currency)
            && Set.of("Users", "Trip", "Home", "Work").contains(icon));
    db.update(
        "insert into teams(id,name,currency,description,icon) values(?,?,?,?,?)",
        id,
        form.name.strip(),
        currency,
        Objects.requireNonNullElse(form.description, ""),
        icon);
    db.update("insert into members values(?,?,'OWNER')", id, user(jwt));
    log(id, user(jwt), "CREATE", form.name);
    return id;
  }

  String access(UUID team, UUID person, boolean write) {
    if (write)
      db.queryForObject(
          "select id from teams where id=? and not archived for update", UUID.class, team);
    return db.queryForObject(
        "select role from members where team=? and person=? and role in ('OWNER','ADMIN','MEMBER')",
        String.class,
        team,
        person);
  }

  void log(UUID team, UUID actor, String kind, String detail) {
    db.update(
        "insert into events values(?,?,?,?,jsonb_build_object('detail',?::text))",
        UUID.randomUUID(),
        team,
        actor,
        kind,
        detail);
    notifyMembers(team, kind);
  }

  void notifyMembers(UUID team, String kind) {
    db.update(
        "insert into alerts(id,person,message) select gen_random_uuid(),person,t.name||' · '||? from members join teams t on t.id=team join account a on a.id=person where team=? and role<>'LEFT' and a.notifications",
        kind,
        team);
  }

  @PostMapping("/{team}/{action:accept|decline|invite|archive|rename|promote|leave|remove}")
  void change(
      @AuthenticationPrincipal Jwt jwt,
      @PathVariable UUID team,
      @PathVariable String action,
      @RequestParam(defaultValue = "") String value) {
    UUID me = user(jwt);
    require(value.length() < 251);
    if (action.equals("accept") || action.equals("decline")) {
      db.queryForObject(
          "select id from teams where id=? and not archived for update", UUID.class, team);
      require(
          db.update(
                  "update members set role=? where team=? and person=? and role='INVITED'",
                  action.equals("accept") ? "MEMBER" : "LEFT",
                  team,
                  me)
              == 1);
      log(team, me, action, me.toString());
      return;
    }
    String role = access(team, me, true);
    if (!action.equals("leave")
        && !role.equals("OWNER")
        && !(role.equals("ADMIN") && action.equals("invite")))
      throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    String detail = value;
    switch (action) {
      case "invite" -> {
        UUID target =
            db.queryForObject(
                "select id from account where email=?",
                UUID.class,
                value.strip().toLowerCase(Locale.ROOT));
        require(
            db.update(
                    "insert into members values(?,?,'INVITED') on conflict(team,person) do update set role='INVITED' where members.role='LEFT'",
                    team,
                    target)
                == 1);
        detail = target.toString();
      }
      case "rename" -> {
        require(!value.isBlank() && value.length() <= 80);
        db.update("update teams set name=? where id=?", value, team);
      }
      case "promote" ->
          require(
              db.update(
                      "update members set role='ADMIN' where team=? and person=? and role='MEMBER'",
                      team,
                      UUID.fromString(value))
                  == 1);
      case "archive" -> {
        clear(team);
        db.update("update teams set archived=true where id=?", team);
      }
      default -> {
        clear(team);
        UUID target = action.equals("leave") ? me : UUID.fromString(value);
        detail = target.toString();
        require(
            db.update(
                    "update members set role='LEFT' where team=? and person=? and role in ('MEMBER','ADMIN')",
                    team,
                    target)
                == 1);
      }
    }
    log(team, me, action, detail);
  }

  void clear(UUID team) {
    require(
        db.queryForList(
                "select person from postings join events on event=id where team=? group by person having sum(delta)<>0",
                team)
            .isEmpty());
    require(db.queryForList("select id from pending where team=?", team).isEmpty());
  }
}
