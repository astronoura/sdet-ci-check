package framework.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

/** Android's own dialog: not part of the app. */
public class PermissionDialog extends BaseScreen {
    private static final By DENY = AppiumBy.id("com.android.permissioncontroller:id/permission_deny_button");
    private static final By WHILE_USING =
            AppiumBy.id("com.android.permissioncontroller:id/permission_allow_foreground_only_button");

    public PermissionDialog(AndroidDriver driver) {
        super(driver);
        visible(DENY);
    }

    public void deny() {
        tap(DENY);
    }

    public void allowWhileUsing() {
        tap(WHILE_USING);
    }
}
