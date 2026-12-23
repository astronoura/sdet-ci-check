import org.testng.*; import org.testng.annotations.*;
public class SelfAssertTest { @Test public void price() { Assert.assertEquals("$362.00", "$366.00", "order total"); } @Test public void list() { Assert.assertEquals(java.util.List.of("a", "b"), java.util.List.of("a", "c")); } }
