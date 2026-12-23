import org.testng.*; import org.testng.annotations.*;
public class GrpPlain { @BeforeMethod public void open() { System.out.println("  open"); } @AfterMethod public void close() { System.out.println("  close"); } @Test(groups = "smoke") public void smoke() { System.out.println("  smoke ran"); } }
