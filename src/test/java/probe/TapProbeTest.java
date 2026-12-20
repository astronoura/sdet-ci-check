package probe;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;
import org.testng.annotations.Test;

public class TapProbeTest extends Probe {
    static final By ALLOW = AppiumBy.id("com.android.permissioncontroller:id/permission_allow_foreground_only_button");

    void once(String name, long pause) {
        step(name, () -> {
            driver = start(base().setAppWaitActivity("com.saucelabs.mydemoapp.android.view.activities.MainActivity"));
            try {
                wait(AppiumBy.accessibilityId("View menu")).click();
                wait(AppiumBy.androidPredicateString("text == 'Geo Location'")).click();
                wait(ALLOW);
                Thread.sleep(pause);
                int taps = 0;
                for (var b = driver.findElements(ALLOW); !b.isEmpty() && taps < 6; b = driver.findElements(ALLOW)) { b.getFirst().click(); taps++; Thread.sleep(2500); }
                return "taps needed: " + taps + ", in front: " + driver.getCurrentPackage();
            } finally { driver.quit(); }
        });
    }

    @Test
    public void taps() {
        for (int i = 1; i <= 6; i++) {
            once("at once " + i, 0);
            once("after 1 s " + i, 1000);
        }
    }
}
