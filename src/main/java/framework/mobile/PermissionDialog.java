package framework.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;

/** Android's own dialog: not part of the app. */
public class PermissionDialog extends BaseScreen {
    private static final By DENY = button("permission_deny_button");
    private static final By WHILE_USING = button("permission_allow_foreground_only_button");

    public PermissionDialog(AndroidDriver driver) {
        super(driver);
        visible(DENY);
    }

    public void deny() {
        tapUntilGone(DENY);
    }

    public void allowWhileUsing() {
        tapUntilGone(WHILE_USING);
    }

    /** Android can ignore a tap while the dialog is still opening. */
    private void tapUntilGone(By button) {
        wait.ignoring(StaleElementReferenceException.class).until(d -> {
            var found = d.findElements(button);
            found.forEach(WebElement::click);
            return found.isEmpty();
        });
    }

    private static By button(String id) {
        return AppiumBy.id("com.android.permissioncontroller:id/" + id);
    }
}
