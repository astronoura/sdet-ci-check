package framework.ui;

import framework.driver.DriverManager;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;

import java.lang.reflect.Method;

@Listeners(ScreenshotOnFailure.class)
public abstract class BaseTest {
    @BeforeMethod(alwaysRun = true)
    public void startBrowser(Method method, Object[] args) {
        System.out.println("RUN " + method.getName() + java.util.Arrays.toString(args) + " on " + Thread.currentThread().getName());
        DriverManager.start();
    }

    @AfterMethod(alwaysRun = true)
    public void quitBrowser() {
        DriverManager.quit();
    }

    protected WebDriver driver() {
        return DriverManager.driver();
    }
}
