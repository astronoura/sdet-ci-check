import org.testng.annotations.*;
@Listeners(Log.class) public class DMismatch {
  @DataProvider public Object[][] rows() { return new Object[][] {{"1"}}; }
  @Test(dataProvider = "rows") public void login(int u) {} }
