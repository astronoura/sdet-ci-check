package framework;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import framework.config.Config;
import framework.data.Role;
import framework.data.TestData;
import framework.data.User;
import framework.data.Users;
import org.testng.annotations.Test;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.stream.Stream;

import static org.testng.Assert.*;

public class FrameworkTest {
    private final List<User> users = TestData.listOf("testdata/users.json", User.class);

    @Test(groups = "unit")
    public void loadsUsers() {
        assertEquals(users.size(), 5);
        assertEquals(users.get(0).role(), Role.ADMIN);
    }

    @Test(groups = "unit")
    public void missingFile() {
        FrameworkException e = expectThrows(FrameworkException.class, () -> TestData.listOf("testdata/userz.json", User.class));
        System.out.println("MISSING: " + e.getMessage());
        assertTrue(e.getMessage().contains("testdata/userz.json"));
    }

    @Test(groups = "unit")
    public void brokenFile() {
        FrameworkException e = expectThrows(FrameworkException.class, () -> TestData.listOf("testdata/broken.json", User.class));
        System.out.println("BROKEN: " + e.getMessage() + " | CAUSE: " + e.getCause().getClass().getName() + ": " + e.getCause().getMessage().lines().findFirst().orElse(""));
        assertNotNull(e.getCause());
    }

    @Test(groups = "unit")
    public void extraField() {
        FrameworkException e = expectThrows(FrameworkException.class, () -> TestData.listOf("testdata/extra-field.json", User.class));
        System.out.println("EXTRA: " + e.getCause().getClass().getName() + ": " + e.getCause().getMessage().lines().findFirst().orElse(""));
    }

    @Test(groups = "unit")
    public void lowercaseRole() {
        FrameworkException e = expectThrows(FrameworkException.class, () -> TestData.listOf("testdata/lowercase-role.json", User.class));
        System.out.println("LOWER: " + e.getCause().getClass().getName() + ": " + e.getCause().getMessage().lines().findFirst().orElse(""));
    }

    @Test(groups = "unit")
    public void queries() {
        assertEquals(Users.activeWithRole(users, Role.ADMIN).size(), 1);
        Map<String, List<String>> byCountry = Users.emailsByCountry(users);
        System.out.println("BYCOUNTRY: " + byCountry);
        assertEquals(byCountry.get("Egypt"), List.of("sara@example.com", "omar@example.com", "mona@example.com"));
        assertTrue(Users.firstActive(users, Role.SELLER).isPresent());
        assertTrue(Users.firstActive(List.of(), Role.SELLER).isEmpty());
    }

    @Test(groups = "unit")
    public void uniqueEmails() {
        Set<String> emails = new HashSet<>();
        for (int i = 0; i < 1000; i++) emails.add(TestData.uniqueEmail("qa"));
        assertEquals(emails.size(), 1000);
        System.out.println("EMAIL: " + TestData.uniqueEmail("qa"));
    }

    @Test(groups = "unit")
    public void timestampOnlyCollides() {
        Set<String> emails = new HashSet<>();
        for (int i = 0; i < 1000; i++) emails.add("qa+" + System.currentTimeMillis() + "@example.com");
        System.out.println("TIMESTAMP ONLY: " + emails.size() + " unique of 1000");
    }

    @Test(groups = "unit")
    public void withEmail() {
        User copy = users.get(0).withEmail("new@example.com");
        assertEquals(copy.email(), "new@example.com");
        assertEquals(users.get(0).email(), "sara@example.com");
        assertNotEquals(copy, users.get(0));
        assertEquals(users.get(0).withEmail("sara@example.com"), users.get(0));
    }

    @Test(groups = "unit")
    public void config() {
        assertEquals(Config.get("greeting"), "مرحبا"); System.out.println("HEADLESS: " + Config.getBoolean("headless") + " BROWSER: " + Config.get("browser") + " GREETING: " + Config.get("greeting"));
        assertEquals(Config.getInt("timeoutSeconds"), 10);
        FrameworkException e = expectThrows(FrameworkException.class, () -> Config.get("nope"));
        System.out.println("NOKEY: " + e.getMessage());
        e = expectThrows(FrameworkException.class, () -> Config.getInt("retries"));
        System.out.println("BADINT: " + e.getMessage());
        e = expectThrows(FrameworkException.class, () -> Config.getBoolean("fast"));
        System.out.println("BADBOOL: " + e.getMessage());
    }

    @Test(groups = "unit")
    public void overrideInTest() {
        System.setProperty("configCheck", "from -D");
        try {
            assertEquals(Config.get("configCheck"), "from -D");
        } finally {
            System.clearProperty("configCheck");
        }
    }

    // ---- the traps the lesson describes ----

    @Test(groups = "unit")
    public void traps() throws Exception {
        try {
            List.of("a", "b").add("c");
        } catch (Exception e) {
            System.out.println("LISTOF: " + e.getClass().getName() + ": " + e.getMessage());
        }
        try {
            List<String> fixed = java.util.Arrays.asList("a", "b");
            fixed.set(0, "z");
            System.out.println("ASLIST set ok: " + fixed);
            fixed.add("c");
        } catch (Exception e) {
            System.out.println("ASLIST add: " + e.getClass().getName());
        }
        try {
            List<String> l = Stream.of("a").toList();
            l.add("b");
        } catch (Exception e) {
            System.out.println("TOLIST: " + e.getClass().getName());
        }
        try {
            Stream<String> s = Stream.of("a", "b");
            s.count();
            s.count();
        } catch (Exception e) {
            System.out.println("REUSE: " + e.getClass().getName() + ": " + e.getMessage());
        }
        ObjectMapper m = new ObjectMapper();
        try (InputStream in = getClass().getClassLoader().getResourceAsStream("testdata/users.json")) {
            @SuppressWarnings("unchecked")
            List<User> raw = m.readValue(in, List.class);
            System.out.println("RAW element class: " + ((Object) raw.get(0)).getClass().getName());
            String n = raw.get(0).name();
            System.out.println(n);
        } catch (ClassCastException e) {
            System.out.println("CCE: " + e.getMessage());
        }
        JsonNode node = m.readTree("{\"data\":[{\"email\":\"a@b.c\"}]}");
        System.out.println("PATH: '" + node.path("data").path(0).path("email").asText() + "' MISSING PATH: '" + node.path("nope").path(0).path("email").asText() + "'");
        try {
            node.get("nope").asText();
        } catch (NullPointerException e) {
            System.out.println("GET NPE: " + e.getMessage());
        }
        System.out.println("PARSEBOOL yes: " + Boolean.parseBoolean("yes") + " TRUE: " + Boolean.parseBoolean("TRUE") + " ' true': " + Boolean.parseBoolean(" true"));
        Properties p = new Properties();
        try (InputStream in = getClass().getClassLoader().getResourceAsStream("config.properties")) {
            p.load(in);
        }
        System.out.println("PROPS STREAM greeting: " + p.getProperty("greeting") + " equals? " + "مرحبا".equals(p.getProperty("greeting")));
        List<Integer> nums = new ArrayList<>(List.of(1, 2, 3));
        try {
            for (Integer x : nums) if (x == 2) nums.remove(x);
        } catch (Exception e) {
            System.out.println("CME: " + e.getClass().getName());
        }
        System.out.println("HASHSET ORDER: " + new HashSet<>(List.of("banana", "apple", "cherry", "date", "elderberry", "fig")));
        System.out.println("SYSPROP headless: " + System.getProperty("headless") + " env? " + System.getenv("headless"));
    }
}
