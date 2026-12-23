import org.testng.*; import org.testng.annotations.*;
public class AfterFail { @AfterMethod public void close() { System.out.println("  close"); } @Test public void a() { Assert.fail("a"); } }
