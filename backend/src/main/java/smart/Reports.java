package smart;

import java.time.Duration;
import java.util.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.annotation.*;
import org.springframework.context.annotation.*;
import org.springframework.data.redis.cache.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.*;
import org.springframework.web.bind.annotation.*;

@Configuration
@EnableCaching
@ConditionalOnProperty(name = "smart.redis", matchIfMissing = true)
class Caching implements org.springframework.cache.annotation.CachingConfigurer {
  @Override
  public org.springframework.cache.interceptor.CacheErrorHandler errorHandler() {
    return new org.springframework.cache.interceptor.LoggingCacheErrorHandler();
  }

  @Bean
  RedisCacheConfiguration defaults(
      @org.springframework.beans.factory.annotation.Value("${smart.cache-minutes:5}") long ttl) {
    return RedisCacheConfiguration.defaultCacheConfig()
        .serializeValuesWith(
            org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair
                .fromSerializer(
                    new org.springframework.data.redis.serializer.GenericToStringSerializer<>(
                        Long.class)))
        .entryTtl(Duration.ofMinutes(ttl));
  }
}

@RestController
class Reports {
  private final JdbcTemplate db;
  private final org.springframework.data.redis.core.StringRedisTemplate cache;
  private final boolean enabled;
  private final Duration ttl;

  Reports(
      JdbcTemplate db,
      org.springframework.data.redis.core.StringRedisTemplate cache,
      @org.springframework.beans.factory.annotation.Value("${smart.redis:true}") boolean enabled,
      @org.springframework.beans.factory.annotation.Value("${smart.cache-minutes:5}")
          long minutes) {
    this.db = db;
    this.cache = cache;
    this.enabled = enabled;
    ttl = Duration.ofMinutes(minutes);
  }

  @GetMapping("/api/spending")
  @Transactional(isolation = Isolation.REPEATABLE_READ, readOnly = true)
  List<Map<String, Object>> report(@AuthenticationPrincipal Jwt jwt) {
    var rows =
        db.queryForList(
            """
    select t.id,t.name,t.currency,count(e.id) as version from members m join teams t on t.id=m.team
    left join events e on e.team=t.id where m.person=? and role in ('MEMBER','OWNER','ADMIN')
    group by t.id order by t.name,t.id
    """,
            Auth.user(jwt));
    if (rows.isEmpty()) return rows;
    var keys = rows.stream().map(r -> "spending::" + r.get("id") + ":" + r.get("version")).toList();
    boolean available = enabled;
    List<String> hits = null;
    if (enabled)
      try {
        hits = cache.opsForValue().multiGet(keys);
      } catch (org.springframework.dao.DataAccessException failure) {
        available = false;
      }
    var misses = new LinkedHashMap<UUID, Integer>();
    for (int i = 0; i < rows.size(); i++) {
      String value = hits == null ? null : hits.get(i);
      if (value == null) misses.put((UUID) rows.get(i).get("id"), i);
      else rows.get(i).put("total", Long.parseLong(value));
    }
    io.micrometer.core.instrument.Metrics.counter("smart.reports.misses").increment(misses.size());
    io.micrometer.core.instrument.Metrics.counter("smart.reports.hits")
        .increment(rows.size() - misses.size());
    if (!misses.isEmpty()) {
      var totals = new HashMap<UUID, Long>();
      new org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate(db)
          .query(
              """
      select team,sum((body->'entry'->>'amount')::bigint) total from events
      where team in (:teams) and kind='EXPENSE' and not exists(select from resolutions where source=events.id)
      group by team
      """,
              Map.of("teams", misses.keySet()),
              rs -> {
                totals.put(rs.getObject(1, UUID.class), rs.getLong(2));
              });
      misses.forEach((team, i) -> rows.get(i).put("total", totals.getOrDefault(team, 0L)));
      if (available)
        try {
          cache.executePipelined(
              (org.springframework.data.redis.core.RedisCallback<Object>)
                  connection -> {
                    for (int i : misses.values())
                      connection
                          .stringCommands()
                          .setEx(
                              keys.get(i).getBytes(java.nio.charset.StandardCharsets.UTF_8),
                              ttl.toSeconds(),
                              rows.get(i)
                                  .get("total")
                                  .toString()
                                  .getBytes(java.nio.charset.StandardCharsets.UTF_8));
                    return null;
                  });
        } catch (org.springframework.dao.DataAccessException ignored) {
          io.micrometer.core.instrument.Metrics.counter("smart.reports.cache.errors").increment();
        }
    }
    return rows;
  }
}
