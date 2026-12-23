import org.testng.annotations.*;
public class ThrowsTest { @DataProvider public Object[][] rows() { throw new IllegalStateException("users.xlsx not found"); } @Test(dataProvider = "rows") public void login(String u) {} @Test public void other() {} }
