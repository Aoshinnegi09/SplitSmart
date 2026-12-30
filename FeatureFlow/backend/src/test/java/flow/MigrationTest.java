package flow;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.testcontainers.postgresql.PostgreSQLContainer;
import static org.junit.jupiter.api.Assertions.*;

class MigrationTest {
    @Test void redisRoundTrip() throws Exception {
        try (var redis = new org.testcontainers.containers.GenericContainer<>("redis:7-alpine")) {
            redis.start();
            assertEquals("OK", redis.execInContainer("redis-cli", "SET", "flow:test", "v1", "EX", "60").getStdout().trim());
            assertEquals("v1", redis.execInContainer("redis-cli", "GET", "flow:test").getStdout().trim());
            assertEquals("1", redis.execInContainer("redis-cli", "DEL", "flow:test").getStdout().trim());
        }
    }

    @Test void cleanInstallAndRestart() {
        try (var db = new PostgreSQLContainer("postgres:17")) {
            db.start();
            var flyway = Flyway.configure()
                .dataSource(db.getJdbcUrl(), db.getUsername(), db.getPassword()).load();
            assertTrue(flyway.migrate().migrationsExecuted > 0);
            assertEquals(0, flyway.migrate().migrationsExecuted);
            flyway.validate();
        }
    }
}

