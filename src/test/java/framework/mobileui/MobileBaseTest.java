package framework.mobileui;

import framework.mobile.MobileSession;
import framework.mobile.ProductsScreen;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.NoSuchSessionException;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

public abstract class MobileBaseTest {
    private AndroidDriver driver;

    @BeforeMethod(alwaysRun = true)
    public void startApp() {
        long t = System.nanoTime();
        driver = MobileSession.start();
        System.out.println("SESSION ms " + (System.nanoTime() - t) / 1_000_000);
    }

    @AfterMethod(alwaysRun = true)
    public void stopApp(ITestResult result) {
        if (driver == null) return;
        try {
            if (!result.isSuccess()) Evidence.save(driver, result.getMethod().getMethodName());
        } finally {
            close();
        }
    }

    private void close() {
        try {
            driver.quit();
        } catch (NoSuchSessionException e) {
            System.out.println("The session had already ended: " + e.getMessage().lines().findFirst().orElse(""));
        } finally {
            driver = null;
        }
    }

    protected AndroidDriver driver() {
        return driver;
    }

    protected ProductsScreen products() {
        return new ProductsScreen(driver);
    }
}
