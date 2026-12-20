package framework;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.spi.ToolProvider;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("unit")
class ArchitectureTest {
    record Dependency(String from, String to, boolean main) {
        @Override
        public String toString() {
            return from + " uses " + to;
        }
    }

    private static List<Dependency> all;

    @BeforeAll
    static void readTheClasses() {
        ToolProvider jdeps = ToolProvider.findFirst("jdeps").orElseThrow();
        StringWriter out = new StringWriter();
        int exit = jdeps.run(new PrintWriter(out), new PrintWriter(System.err),
                "-verbose:class", "-filter:none", "target/classes", "target/test-classes");
        assertEquals(0, exit, "jdeps exit code");
        all = out.toString().lines()
                .filter(line -> line.startsWith("   "))
                .map(line -> line.trim().split("\\s+"))
                .map(words -> new Dependency(words[0], words[2], java.nio.file.Files.exists(java.nio.file.Path.of("target/classes", words[0].replace('.', '/') + ".class"))))
                .toList();
        System.out.println("DEPS " + all.size());
    }

    private static void nobody(Predicate<String> from, Predicate<String> to, String rule) {
        assertTrue(all.stream().anyMatch(d -> from.test(d.from())), "No class matches this rule: " + rule);
        List<Dependency> broken = all.stream()
                .filter(d -> from.test(d.from()) && to.test(d.to()))
                .toList();
        assertEquals(List.of(), broken, rule);
    }

    private static Predicate<String> in(String... prefixes) {
        return name -> List.of(prefixes).stream().anyMatch(name::startsWith);
    }

    private static final Predicate<String> SELENIUM = in("org.openqa.selenium.");

    @Test
    void testsNeverTouchElements() {
        nobody(in("framework.ui.").and(in("framework.ui.ScreenshotOnFailure").negate()),
                SELENIUM.and(name -> !name.equals("org.openqa.selenium.WebDriver")),
                "UI tests use page objects, not By or WebElement");
    }

    @Test
    void pagesNeverCheck() {
        nobody(in("framework.pages.", "framework.flows."), in("org.testng.", "org.junit.", "org.hamcrest."),
                "pages and flows return values, tests check them");
    }

    @Test
    void onlyTheFactoryKnowsBrowsers() {
        nobody(in("framework.").and(in("framework.driver.DriverFactory").negate()),
                in("org.openqa.selenium.chrome.", "org.openqa.selenium.edge.", "org.openqa.selenium.firefox.", "org.openqa.selenium.remote."),
                "only DriverFactory starts a browser");
    }

    @Test
    void onlyTheSessionStartsPlaywright() {
        nobody(in("framework.").and(in("framework.pw.PwSession").negate()),
                name -> name.equals("com.microsoft.playwright.Playwright") || name.equals("com.microsoft.playwright.BrowserType"),
                "only PwSession creates Playwright and launches browsers");
    }

    @Test
    void playwrightPagesNeverCheck() {
        nobody(in("framework.pw."), in("com.microsoft.playwright.assertions.", "org.testng.", "org.junit."),
                "Playwright pages return locators and values, tests check them");
    }

    @Test
    void onlyTheMobilePackageKnowsAppium() {
        nobody(in("framework.").and(in("framework.mobile.", "framework.mobileui.").negate()), in("io.appium."),
                "Appium stays in framework.mobile");
        nobody(in("framework.mobile."), in("org.testng.", "org.junit.", "framework.pages.", "framework.driver."),
                "screens return values, tests check them");
    }

    @Test
    void apiAndUiStayApart() {
        nobody(in("framework.api."), SELENIUM, "API code never needs a browser");
        nobody(in("framework.pages.", "framework.flows."), in("io.restassured.", "framework.api."), "pages never call the API");
    }

    @Test
    void onlyTheDbPackageWritesSql() {
        nobody(in("framework.").and(in("framework.db.").negate()), in("java.sql."), "SQL stays in framework.db");
    }

    /** The picture, as data: which of our packages each package may use. */
    private static final Map<String, Set<String>> MAY_USE = Map.of(
            "framework", Set.of(),
            "framework.config", Set.of("framework"),
            "framework.checks", Set.of(),
            "framework.data", Set.of("framework", "framework.checks"),
            "framework.driver", Set.of("framework", "framework.config"),
            "framework.pages", Set.of("framework.config", "framework.data"),
            "framework.flows", Set.of("framework.pages", "framework.data"));

    @Test
    void packagesFollowThePicture() {
        MAY_USE.forEach((from, allowed) -> {
            List<String> extra = all.stream()
                    .filter(d -> d.main() && packageOf(d.from()).equals(from))
                    .map(d -> packageOf(d.to()))
                    .filter(to -> to.startsWith("framework") && !to.equals(from) && !allowed.contains(to))
                    .distinct()
                    .toList();
            assertEquals(List.of(), extra, from + " uses packages the picture does not allow");
        });
    }

    private static String packageOf(String className) {
        return className.substring(0, className.lastIndexOf('.'));
    }
}
