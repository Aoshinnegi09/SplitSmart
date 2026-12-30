package smart;

import static smart.Auth.*;

import java.time.LocalDate;
import java.util.*;
import org.springframework.jdbc.core.namedparam.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@Transactional(
    readOnly = true,
    isolation = org.springframework.transaction.annotation.Isolation.REPEATABLE_READ)
class History {
  private final NamedParameterJdbcTemplate db;
  private final Groups groups;

  History(NamedParameterJdbcTemplate db, Groups groups) {
    this.db = db;
    this.groups = groups;
  }

  @GetMapping("/history/{type:expenses|private|alerts|activity}")
  Object page(
      @AuthenticationPrincipal Jwt jwt,
      @PathVariable String type,
      @RequestParam(required = false) UUID team,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "15") int size,
      @RequestParam(defaultValue = "") String q,
      @RequestParam(defaultValue = "") String category,
      @RequestParam(defaultValue = "Newest") String sort,
      @RequestParam(required = false) LocalDate start,
      @RequestParam(required = false) LocalDate end) {
    require(page >= 0 && size >= 1 && size <= 100 && q.length() <= 100 && category.length() <= 50);
    UUID person = user(jwt);
    if (type.equals("expenses") || type.equals("activity")) {
      require(team != null);
      groups.access(team, person, false);
    }
    String source =
        switch (type) {
          case "expenses" ->
              """
      select e.id,e.actor,e.created,e.body::text as body,e.body->'entry'->>'title' as title,
      e.body->'entry'->>'category' category,(e.body->'entry'->>'amount')::bigint amount,
      (e.body->'entry'->>'date')::date as day,exists(select from receipts where event=e.id) receipt
      from events e where team=:team and kind='EXPENSE' and not exists(select from resolutions where source=e.id)
      """;
          case "activity" ->
              "select id,actor,created,kind title,kind category,created::date as day,0 amount,body::text as body from events where team=:team";
          case "alerts" ->
              "select id,message title,created,created::date as day,seen,'' category,0 amount from alerts where person=:person";
          default ->
              "select p.id,p.title,p.created,p.day,p.kind,coalesce(c.name,p.category) category,p.amount from personal p left join private_categories c on c.person=p.person and c.id=p.category_id where p.person=:person";
        };
    String order =
        switch (sort) {
          case "Newest" -> "day desc,created desc";
          case "Oldest" -> "day,created";
          case "Largest" -> "amount desc,day desc";
          default -> throw new IllegalArgumentException();
        };
    var params =
        new MapSqlParameterSource()
            .addValue("team", team)
            .addValue("person", person)
            .addValue("q", q)
            .addValue("category", category)
            .addValue("start", start)
            .addValue("end", end)
            .addValue("size", size)
            .addValue("offset", (long) page * size);
    String filtered =
        " from ("
            + source
            + ") x where true"
            + (q.isBlank() ? "" : " and strpos(lower(title),lower(:q))>0")
            + (category.isEmpty() ? "" : " and category=:category")
            + (start == null ? "" : " and day>=:start")
            + (end == null ? "" : " and day<=:end");
    var rows =
        db.queryForList(
            "select *" + filtered + " order by " + order + ",id limit :size offset :offset",
            params);
    return Map.of(
        "rows",
        rows,
        "total",
        db.queryForObject("select count(*)" + filtered, params, Long.class),
        "page",
        page);
  }
}
