import org.testng.*; import org.testng.annotations.*;
public class ClassFails { @BeforeClass public void login() { throw new IllegalStateException("login"); } @BeforeMethod(alwaysRun = true) public void open() { System.out.println("  open"); } @AfterMethod(alwaysRun = true) public void close() { System.out.println("  close"); } @Test public void a() {} @Test public void b() {} }
