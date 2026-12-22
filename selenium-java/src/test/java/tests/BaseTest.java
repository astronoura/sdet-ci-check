package tests;
import framework.DriverFactory; import org.openqa.selenium.WebDriver; import org.testng.annotations.*;
@Listeners(FailureListener.class)
public abstract class BaseTest { protected WebDriver driver; @BeforeMethod(alwaysRun=true) public void startBrowser(){ driver=DriverFactory.start(); } @AfterMethod(alwaysRun=true) public void stopBrowser(){ if(driver!=null){ driver.quit(); driver=null; } } WebDriver driver(){ return driver; } }
