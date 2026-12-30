package smart;

import static smart.Auth.*;

import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@Entity
@Table(name = "personal")
class PrivateItem {
  @Id
  @Column(name = "id")
  public UUID id;

  public UUID person;
  public String title, category, kind;
  public LocalDate day;
  public long amount;
  public java.time.Instant created;
}

interface Items extends JpaRepository<PrivateItem, UUID> {
  @org.springframework.data.jpa.repository.Query(
      value =
          "select p.id,title,coalesce(c.name,p.category) category,cast(p.day as text) as day,amount,kind from personal p left join private_categories c on c.id=p.category_id and c.person=p.person where p.person=:person order by p.created desc,p.id",
      nativeQuery = true)
  List<Map<String, Object>> history(UUID person);
}

@RestController
@RequestMapping("/api")
@Transactional
class Personal {
  private final JdbcTemplate db;
  private final Items items;

  Personal(JdbcTemplate db, Items items) {
    this.db = db;
    this.items = items;
  }

  record Item(
      @NotBlank @Size(max = 100) String title,
      @NotBlank @Size(max = 50) String category,
      @Positive @Max(100000000000L) long amount,
      @NotNull LocalDate date,
      @NotNull @Pattern(regexp = "BUDGET|SPEND") String kind,
      UUID categoryId) {}

  record Category(@NotBlank @Size(max = 50) String name, boolean archived) {}

  @GetMapping("/categories")
  Object categories(@AuthenticationPrincipal Jwt jwt) {
    return db.queryForList(
        "select id,name,archived from private_categories where person=? order by archived,lower(name)",
        user(jwt));
  }

  @PostMapping("/categories")
  UUID create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody Category category) {
    return db.queryForObject(
        "insert into private_categories(person,name) values(?,?) returning id",
        UUID.class,
        user(jwt),
        category.name.strip());
  }

  @PostMapping("/categories/{id}")
  void edit(
      @AuthenticationPrincipal Jwt jwt,
      @PathVariable UUID id,
      @Valid @RequestBody Category category) {
    require(
        db.update(
                "update private_categories set name=?,archived=? where id=? and person=?",
                category.name.strip(),
                category.archived,
                id,
                user(jwt))
            == 1);
  }

  @GetMapping("/personal")
  Object list(@AuthenticationPrincipal Jwt jwt) {
    return items.history(user(jwt));
  }

  @PostMapping("/personal")
  UUID save(
      @AuthenticationPrincipal Jwt jwt,
      @Valid @RequestBody Item item,
      @RequestHeader("Idempotency-Key") UUID key) {
    UUID id = UUID.randomUUID(), me = user(jwt);
    db.queryForObject("select id from account where id=? for update", UUID.class, me);
    String payload = digest("personal" + item);
    if (db.update(
            "insert into requests values(?,?,?,?) on conflict do nothing", me, key, payload, id)
        == 0)
      return db.queryForObject(
          "select result from requests where actor=? and token=? and payload=?",
          UUID.class,
          me,
          key,
          payload);
    String label = item.category;
    if (item.categoryId != null)
      label =
          db.queryForObject(
              "select name from private_categories where person=? and id=? and not archived for share",
              String.class,
              me,
              item.categoryId);
    db.update(
        "insert into personal(id,person,title,category,day,amount,kind,category_id) values(?,?,?,?,?,?,?,?)",
        id,
        me,
        item.title,
        label,
        item.date,
        item.amount,
        item.kind,
        item.categoryId);
    var start = item.date.withDayOfMonth(1);
    var end = start.plusMonths(1);
    db.update(
        """
      with budget as (
        select id,amount from personal where person=? and kind='BUDGET' and day>=? and day<? order by created desc,id limit 1
      ), usage as (
        select coalesce(sum(amount),0) total from personal where person=? and kind='SPEND' and day>=? and day<?
      ), crossed as (
        insert into budget_alerts select id,p from budget cross join usage cross join (values (80),(100)) levels(p)
        where total*100>=amount*p on conflict do nothing returning threshold
      )
      insert into alerts(id,person,message)
      select gen_random_uuid(),a.id,? || ' budget reached ' || threshold || '%' from crossed cross join account a where a.id=? and a.notifications
      """,
        me, start, end, me, start, end, start.toString().substring(0, 7), me);
    return id;
  }

  @PostMapping("/alerts/{id}/read")
  void mark(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
    require(db.update("update alerts set seen=true where person=? and id=?", user(jwt), id) == 1);
  }

  @PostMapping("/alerts/read")
  void read(@AuthenticationPrincipal Jwt jwt) {
    db.update("update alerts set seen=true where person=?", user(jwt));
  }
}
