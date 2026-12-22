package mobile.tests;

import io.appium.java_client.android.options.UiAutomator2Options;
import mobile.Phone;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

public abstract class BaseTest {

    /** A test class can ask for other settings, like autoGrantPermissions. */
    protected UiAutomator2Options options() {
        return Phone.defaults();
    }

    @BeforeMethod(alwaysRun = true)
    public void startPhone() {
        Phone.start(options());
    }

    @AfterMethod(alwaysRun = true)
    public void stopPhone(ITestResult result) {
        try {
            if (!result.isSuccess()) {
                String name = result.getTestClass().getRealClass().getSimpleName() + "-" + result.getName()
                        + (result.getParameters().length > 0 ? "-" + result.getParameters()[0] : "");
                Evidence.save(name.replaceAll("[^A-Za-z0-9-]", "_"), true);
            }
        } finally {
            Phone.quit();
        }
    }
}
