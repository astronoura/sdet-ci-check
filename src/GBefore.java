import org.testng.annotations.*;
@Listeners(Log.class) public class GBefore {
  @BeforeMethod public void open() { throw new IllegalStateException("no browser"); }
  @Test public void one() {} @Test public void two() {} }
