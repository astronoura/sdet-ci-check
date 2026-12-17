package framework.db;

import framework.FrameworkException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** The Db helper's tests, written once and run on each database. */
abstract class DbContract {
    abstract Db db();

    abstract String countSessionsSql();

    @BeforeEach
    void table() {
        db().update("DROP TABLE IF EXISTS people");
        db().update("CREATE TABLE people (id INT PRIMARY KEY, name VARCHAR(50) NOT NULL, age INT, salary DECIMAL(10,2), seen TIMESTAMP WITH TIME ZONE)");
        db().update("INSERT INTO people (id, name, age, salary) VALUES (1, ?, 30, 1500), (2, 'Mona', NULL, 2000.5), (3, 'Omar', 41, 900)", "O'Brien");
    }

    @Test
    void aNameWithAQuoteIsFound() {
        assertEquals(1, db().one("SELECT id FROM people WHERE name = ?", "O'Brien").get("id"));
    }

    @Test
    void injectionTextIsJustText() {
        assertEquals(List.of(), db().rows("SELECT * FROM people WHERE name = ?", "x' OR '1'='1"));
    }

    @Test
    void nullComesBackAsNull() {
        Map<String, Object> mona = db().one("SELECT age, salary FROM people WHERE id = 2");
        assertNull(mona.get("age"));
        assertEquals(new BigDecimal("2000.50"), mona.get("salary"));
    }

    @Test
    void oneNeedsExactlyOneRow() {
        FrameworkException e = assertThrows(FrameworkException.class, () -> db().one("SELECT * FROM people"));
        assertTrue(e.getMessage().startsWith("Expected 1 row, got 3"), e.getMessage());
    }

    @Test
    void orderWithoutOrderBy() {
        db().update("UPDATE people SET age = 31 WHERE id = 1");
        List<Object> ids = db().rows("SELECT id FROM people").stream().map(r -> r.get("id")).toList();
        System.out.println(getClass().getSimpleName() + " order without ORDER BY: " + ids);
        assertEquals(List.of(1, 2, 3), db().rows("SELECT id FROM people ORDER BY id").stream().map(r -> r.get("id")).toList());
    }

    @Test
    void timeAsAnInstant() {
        OffsetDateTime when = OffsetDateTime.parse("2026-12-17T10:00:00+02:00");
        db().update("UPDATE people SET seen = ? WHERE id = 1", when);
        Object read = db().one("SELECT seen FROM people WHERE id = 1").get("seen");
        System.out.println(getClass().getSimpleName() + " read back: " + read + " (" + read.getClass().getSimpleName() + ")");
    }

    @Test
    void closesEveryConnection() {
        long before = ((Number) db().one(countSessionsSql()).get("n")).longValue();
        for (int i = 0; i < 50; i++) db().rows("SELECT * FROM people");
        assertEquals(before, ((Number) db().one(countSessionsSql()).get("n")).longValue());
    }
}
