import org.testng.*; import org.testng.annotations.*;
public class Grp { @BeforeMethod(alwaysRun = true) public void open() { System.out.println("  open"); } @AfterMethod(alwaysRun = true) public void close() { System.out.println("  close"); } @Test(groups = "smoke") public void smoke() { System.out.println("  smoke ran"); } @Test public void other() { System.out.println("  other ran"); } }
