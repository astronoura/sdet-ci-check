package framework.db;

import org.junit.jupiter.api.Tag;

@Tag("unit")
class H2DbTest extends DbContract {
    private static final Db DB = new Db("jdbc:h2:mem:contract;DB_CLOSE_DELAY=-1", "sa", "");

    @Override
    Db db() {
        return DB;
    }

    @Override
    String countSessionsSql() {
        return "SELECT COUNT(*) AS n FROM INFORMATION_SCHEMA.SESSIONS";
    }
}
