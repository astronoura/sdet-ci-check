package tests;
import framework.*; import java.lang.reflect.Method; import org.openqa.selenium.WebDriver; import org.testng.annotations.*; import org.testng.xml.XmlTest;
@Listeners(FailureListener.class)
public abstract class BaseTest {
  @BeforeMethod(alwaysRun=true) public void startBrowser(Method m,XmlTest xml){ String b=xml.getParameter("browser"); DriverManager.start(b!=null?b:Config.get("browser"),getClass().getSimpleName()+"."+m.getName()); }
  @AfterMethod(alwaysRun=true) public void stopBrowser(){ DriverManager.quit(); }
  protected WebDriver driver(){ return DriverManager.get(); } }
