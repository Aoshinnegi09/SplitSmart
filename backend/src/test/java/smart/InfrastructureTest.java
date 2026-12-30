package smart;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.UUID;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.postgresql.PostgreSQLContainer;

class InfrastructureTest {
  @Test
  void deniedMembershipStopsHistoryRead() {
    var db = mock(JdbcTemplate.class);
    var groups = mock(Groups.class);
    var user = UUID.randomUUID();
    var team = UUID.randomUUID();
    var jwt = mock(org.springframework.security.oauth2.jwt.Jwt.class);
    when(jwt.getSubject()).thenReturn(user.toString());
    when(groups.access(team, user, false)).thenThrow(IllegalArgumentException.class);
    var ledger = new Ledger(groups, db, new tools.jackson.databind.ObjectMapper());
    assertThrows(IllegalArgumentException.class, () -> ledger.read(jwt, team, false));
    verifyNoInteractions(db);
  }

  @Test
  @EnabledIfEnvironmentVariable(named = "TEST_POSTGRES", matches = "true")
  void freshPostgresRejectsUnbalancedPosting() {
    try (var pg =
        new PostgreSQLContainer("postgres:16-alpine").withPassword(UUID.randomUUID().toString())) {
      pg.start();
      var source = new DriverManagerDataSource(pg.getJdbcUrl(), pg.getUsername(), pg.getPassword());
      Flyway.configure().dataSource(source).load().migrate();
      var db = new JdbcTemplate(source);
      var user = UUID.randomUUID();
      var team = UUID.randomUUID();
      var event = UUID.randomUUID();
      db.update("insert into account values(?,?,?,?)", user, "fixture@example.test", "Fixture", "");
      db.update("insert into teams values(?,?)", team, "Fixture");
      db.update("insert into events values(?,?,?,'EXPENSE','{}')", event, team, user);
      var failure =
          assertThrows(
              org.springframework.dao.DataAccessException.class,
              () -> db.update("insert into postings values(?,?,1)", event, user));
      assertTrue(failure.getMostSpecificCause().getMessage().contains("Unbalanced event"));
      assertEquals(0, db.queryForObject("select count(*) from postings", Integer.class));
    }
  }
}
