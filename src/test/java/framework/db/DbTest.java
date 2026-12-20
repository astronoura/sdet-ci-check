package framework.db;

import framework.FrameworkException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@Tag("unit")
class DbTest {
    private static final Db DB = new Db("jdbc:h2:mem:dbtest;DB_CLOSE_DELAY=-1", "sa", "");

    @BeforeAll
    static void table() {
        DB.update("DROP TABLE IF EXISTS people");
        DB.update("CREATE TABLE people (id INT PRIMARY KEY, name VARCHAR(50) NOT NULL, age INT, salary DECIMAL(10,2))");
        DB.update("INSERT INTO people VALUES (1, ?, 30, 1500), (2, 'Mona', NULL, 2000.5)", "O'Brien");
    }

    @Test
    void aNameWithAQuoteIsFound() {
        assertEquals(1, DB.one("SELECT id FROM people WHERE name = ?", "O'Brien").get("id"));
    }

    @Test
    void injectionTextIsJustText() {
        assertEquals(List.of(), DB.rows("SELECT * FROM people WHERE name = ?", "x' OR '1'='1"));
    }

    @Test
    void nullComesBackAsNull() {
        Map<String, Object> mona = DB.one("SELECT age, salary FROM people WHERE id = 2");
        assertNull(mona.get("age"));
        assertEquals(new BigDecimal("2000.50"), mona.get("salary"));
        assertNotEquals(new BigDecimal("2000.5"), mona.get("salary"));
    }

    @Test
    void updateCountsRows() {
        assertEquals(0, DB.update("UPDATE people SET age = 31 WHERE name = ?", "Nobody"));
    }

    @Test
    void oneNeedsExactlyOneRow() {
        FrameworkException e = assertThrows(FrameworkException.class, () -> DB.one("SELECT * FROM people"));
        assertTrue(e.getMessage().startsWith("Expected 1 row, got 2"), e.getMessage());
    }

    @Test
    void closesEveryConnection() {
        String sessions = "SELECT COUNT(*) AS n FROM INFORMATION_SCHEMA.SESSIONS";
        long before = (Long) DB.one(sessions).get("n");
        for (int i = 0; i < 50; i++) DB.rows("SELECT * FROM people");
        assertEquals(before, DB.one(sessions).get("n"));
    }
}
