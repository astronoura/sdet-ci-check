import org.testng.*; import org.testng.annotations.*;
public class RowsTest { @DataProvider public Object[][] rows() { return new Object[][] {{"a"}, {"b"}}; } @Test(dataProvider = "rows") public void login(String u) { if (u.equals("b")) throw new SkipException("b"); } @Test(dependsOnMethods = "login") public void after() { System.out.println("  after ran"); } }
