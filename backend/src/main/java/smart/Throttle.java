package smart;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.time.Duration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@ConditionalOnProperty(name = "smart.redis", matchIfMissing = true)
class Throttle extends OncePerRequestFilter {
  final StringRedisTemplate redis;
  private long window;
  private final java.util.Map<String, Integer> local = new java.util.HashMap<>();

  synchronized boolean overLimit(String key, long minute) {
    if (window != minute) {
      local.clear();
      window = minute;
    }
    if (!local.containsKey(key) && local.size() >= 10000) return true;
    return local.merge(key, 1, Integer::sum) > 30;
  }

  Throttle(StringRedisTemplate redis) {
    this.redis = redis;
  }

  protected void doFilterInternal(
      HttpServletRequest req, HttpServletResponse res, FilterChain chain)
      throws IOException, ServletException {
    if (req.getRequestURI().startsWith("/api/auth/")) {
      String key =
          "smart:auth:"
              + Auth.digest(req.getRemoteAddr())
              + ":"
              + System.currentTimeMillis() / 60000;
      boolean blocked = overLimit(key, System.currentTimeMillis() / 60000);
      try {
        Long count = redis.opsForValue().increment(key);
        if (count != null && count == 1) redis.expire(key, Duration.ofSeconds(120));
        blocked |= count != null && count > 30;
      } catch (org.springframework.dao.DataAccessException unavailable) {
        // The in-process window was incremented even while Redis was reachable.
      }
      if (blocked) {
        res.setStatus(429);
        return;
      }
    }
    chain.doFilter(req, res);
  }
}
