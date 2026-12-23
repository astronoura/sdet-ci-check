import org.testng.*; import org.testng.annotations.*;
@Listeners(Log.class) public class ARetryPass { int n;
  @Test(retryAnalyzer = Retry.class) public void flaky() { Assert.assertTrue(++n >= 2, "try " + n); }
  @Test(dependsOnMethods = "flaky") public void after() {} }
