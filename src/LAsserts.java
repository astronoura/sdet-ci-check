import org.testng.*; import org.testng.annotations.*; import java.util.*;
public class LAsserts {
  static void t(String n, Runnable r) { try { r.run(); System.out.println("  " + n + ": pass"); } catch (Throwable e) { System.out.println("  " + n + ": " + e.getClass().getSimpleName() + " " + String.valueOf(e.getMessage()).replace("\n", " ")); } }
  @Test public void all() {
    t("true", () -> Assert.assertTrue(false));
    t("null message", () -> Assert.assertEquals("a", "b"));
    t("2d arrays same", () -> Assert.assertEquals(new Object[][] {{1, 2}}, new Object[][] {{1, 2}}));
    t("linked sets other order", () -> Assert.assertEquals(new LinkedHashSet<>(Arrays.asList(1, 2)), new LinkedHashSet<>(Arrays.asList(2, 1))));
    t("collections typed as Collection, sets", () -> { Collection<Integer> a = new LinkedHashSet<>(Arrays.asList(1, 2)), b = new LinkedHashSet<>(Arrays.asList(2, 1)); Assert.assertEquals(a, b); });
    t("lists other order", () -> Assert.assertEquals(Arrays.asList(1, 2), Arrays.asList(2, 1)));
    t("noOrder arrays", () -> Assert.assertEqualsNoOrder(new Object[] {1, 2}, new Object[] {2, 1}));
    t("maps", () -> Assert.assertEquals(Map.of("a", 1), Map.of("a", 2)));
  } }
