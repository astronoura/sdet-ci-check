package tests;
import static org.testng.Assert.*; import org.testng.SkipException; import org.testng.annotations.Test; import pages.LoginPage;
public class LoginTest extends BaseTest {
  private static String secret(String k){ String v=System.getenv(k); if(v==null||v.isBlank()) throw new SkipException("Set "+k+" to run this test"); return v; }
  @Test public void accountPageAsksForLogin(){ assertTrue(new LoginPage(driver()).openAccount().isOpen()); }
  @Test public void logsIn(){ secret("SHOP_EMAIL"); secret("SHOP_PASSWORD"); fail("not tried here"); } }
