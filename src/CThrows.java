import org.testng.annotations.*;
@Listeners(Log.class) public class CThrows {
  @DataProvider public Object[][] rows() { throw new IllegalStateException("users.xlsx not found"); }
  @Test(dataProvider = "rows") public void login(String u) {} @Test public void other() {} }
