package mobile.tests;

import mobile.Phone;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

public abstract class BaseTest {

    @BeforeMethod(alwaysRun = true)
    public void startPhone() {
        Phone.start(Phone.defaults());
    }

    @AfterMethod(alwaysRun = true)
    public void stopPhone(ITestResult result) {
        try {
            if (!result.isSuccess()) {
                Evidence.save(result.getTestClass().getRealClass().getSimpleName() + "-" + result.getName(), true);
            }
        } finally {
            Phone.quit();
        }
    }
}
