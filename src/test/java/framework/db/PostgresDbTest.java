package framework.db;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.testcontainers.postgresql.PostgreSQLContainer;

@Tag("docker")
class PostgresDbTest extends DbContract {
    private static final PostgreSQLContainer PG = new PostgreSQLContainer("postgres:18-alpine");
    private static Db db;

    @BeforeAll
    static void start() {
        long t = System.nanoTime();
        PG.start();
        System.out.printf("PostgreSQL ready in %.1f s on port %d%n", (System.nanoTime() - t) / 1e9, PG.getMappedPort(5432));
        db = new Db(PG.getJdbcUrl(), PG.getUsername(), PG.getPassword());
    }

    @AfterAll
    static void stop() {
        PG.stop();
    }

    @Override
    Db db() {
        return db;
    }

    @Override
    String countSessionsSql() {
        return "SELECT COUNT(*) AS n FROM pg_stat_activity WHERE datname = current_database()";
    }
}
