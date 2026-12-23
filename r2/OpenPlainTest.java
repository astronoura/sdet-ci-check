import org.testng.annotations.*;
public class OpenPlainTest { static int opened;
  @BeforeMethod public void open() { if (++opened == 1) throw new IllegalStateException("Chrome did not start"); System.out.println("  opened " + opened); }
  @Test public void a() { System.out.println("  a ran"); } @Test public void b() { System.out.println("  b ran"); } @Test public void c() { System.out.println("  c ran"); } }
