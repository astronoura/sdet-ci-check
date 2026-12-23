import org.testng.*; import org.testng.annotations.*;
public class ERowsRetry { static int calls, tries;
  @DataProvider public Object[][] rows() { calls++; return new Object[][] {{"a"}, {"b"}, {"c"}}; }
  @Test(dataProvider = "rows", retryAnalyzer = Retry.class) public void login(String u) { tries++; System.out.println("  try " + u); Assert.fail(u); }
  @AfterSuite public void end() { System.out.println("  provider called " + calls + ", tries " + tries); } }
