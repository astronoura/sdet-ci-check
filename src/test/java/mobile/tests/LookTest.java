package mobile.tests;

import io.appium.java_client.AppiumBy;
import mobile.Phone;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import java.time.Duration;

/** Not a check: a tour that saves each screen's page source and picture. */
public class LookTest extends BaseTest {

    private void tapAndSave(String accessibilityId, String waitFor, String name) {
        var driver = Phone.get();
        var wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.elementToBeClickable(AppiumBy.accessibilityId(accessibilityId))).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId(waitFor)));
        Evidence.save("look/" + name, false);
    }

    @Test(groups = "look")
    public void everyScreen() {
        tapAndSave("Login", "Login-screen", "1-Login");
        tapAndSave("button-sign-up-container", "input-repeat-password", "2-SignUp");
        tapAndSave("Menu", "tab-side-menu-panel", "3-Menu");
        tapAndSave("side-menu-item-permissions", "Permissions-screen", "4-Permissions");
        tapAndSave("Menu", "tab-side-menu-panel", "5-Menu");
        tapAndSave("side-menu-item-data-management", "DataManagement-screen", "6-Data");
        tapAndSave("Forms", "Forms-screen", "7-Forms");
        tapAndSave("Dropdown", "Forms-screen", "8-Dropdown");
    }
}
