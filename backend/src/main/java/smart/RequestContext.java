package smart;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.util.UUID;
import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@Order(org.springframework.core.Ordered.HIGHEST_PRECEDENCE)
class RequestContext extends OncePerRequestFilter {
  private final JdbcTemplate db;

  RequestContext(JdbcTemplate db) {
    this.db = db;
  }

  static void actor(UUID id) {
    var attributes = RequestContextHolder.getRequestAttributes();
    if (attributes != null) attributes.setAttribute("smart.actor", id, 0);
  }

  protected void doFilterInternal(
      HttpServletRequest req, HttpServletResponse res, FilterChain chain)
      throws java.io.IOException, ServletException {
    UUID id = UUID.randomUUID();
    res.setHeader("X-Request-ID", id.toString());
    String path = req.getRequestURI();
    boolean failed = true;
    try (var context = MDC.putCloseable("correlation", id.toString())) {
      if ("cross-site".equals(req.getHeader("Sec-Fetch-Site")) && !"GET".equals(req.getMethod())) {
        res.setStatus(403);
        failed = false;
        return;
      }
      chain.doFilter(req, res);
      failed = false;
    } finally {
      int status = failed ? 500 : res.getStatus();
      String action = null;
      if (path.matches(
          "/api/(auth/(register|login|logout|refresh|forgot|reset)|profile|password|revoke)"))
        action = path.substring(path.lastIndexOf('/') + 1);
      else if (path.contains("/receipts/")) action = "receipt_" + req.getMethod();
      else if (status >= 400 && path.startsWith("/api/")) action = "request_denied";
      if (req.getAttribute("smart.replay") != null) action = "refresh_reuse";
      if (action != null) {
        try {
          db.update(
              "insert into security_events(correlation,actor,action,status) values(?,?,?,?)",
              id,
              req.getAttribute("smart.actor"),
              action,
              status);
        } catch (org.springframework.dao.DataAccessException unavailable) {
          logger.error("Security audit unavailable for request " + id);
          io.micrometer.core.instrument.Metrics.counter("smart.audit.failures").increment();
        }
      }
    }
  }
}
