import org.testng.annotations.*;
@Listeners(Log.class) public class BNoRows {
  @DataProvider public Object[][] rows() { return new Object[0][]; }
  @Test(dataProvider = "rows") public void login(String u) {} }
