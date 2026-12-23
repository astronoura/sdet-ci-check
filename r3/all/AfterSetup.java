import org.testng.*; import org.testng.annotations.*;
public class AfterSetup { @BeforeMethod public void open() { throw new IllegalStateException("x"); } @AfterMethod public void close() { System.out.println("  close"); } @Test public void a() { } }
