package mobile.screens;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class PermissionsScreen extends BaseScreen {
    /** Android's own dialog. Its ids belong to the permission controller, not to the app. */
    private static final By SYSTEM_DIALOG = AppiumBy.androidPredicateString(
            "resource-id BEGINSWITH 'com.android.permissioncontroller:id/'");

    public PermissionsScreen() {
        visible(id("Permissions-screen"));
    }

    public PermissionsScreen flip(String which) {
        tap(id("permission-switch-" + which));
        return this;
    }

    public boolean on(String which) {
        return Boolean.parseBoolean(visible(id("permission-switch-" + which)).getAttribute("checked"));
    }

    public PermissionsScreen waitForSystemDialog() {
        wait.until(d -> present(SYSTEM_DIALOG));
        return this;
    }

    public boolean systemDialogOpen() {
        return present(SYSTEM_DIALOG);
    }

    /** Taps a button of Android's dialog until the dialog is gone: a tap while it opens can be ignored. */
    public PermissionsScreen answer(String button) {
        wait.until(d -> present(SYSTEM_DIALOG));
        By by = text(button);
        wait.until(d -> {
            if (!present(SYSTEM_DIALOG)) {
                return true;
            }
            driver.findElements(by).forEach(org.openqa.selenium.WebElement::click);
            return false;
        });
        return this;
    }
}
