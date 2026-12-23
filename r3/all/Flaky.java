import org.testng.*; import org.testng.annotations.*;
public class Flaky { static int n; @Test public void flaky() { n++; System.out.println("  try " + n); Assert.assertTrue(n > 1); } }
