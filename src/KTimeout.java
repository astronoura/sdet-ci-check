import org.testng.annotations.*;
@Listeners(Log.class) public class KTimeout { @Test(timeOut = 300) public void slow() throws Exception { Thread.sleep(3000); } }
