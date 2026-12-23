import org.testng.annotations.*;
public class PropagateTest { @DataProvider(propagateFailureAsTestFailure = true) public Object[][] rows() { throw new IllegalStateException("users.xlsx not found"); } @Test(dataProvider = "rows") public void login(String u) {} }
