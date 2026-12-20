package probe;

import org.testng.annotations.Test;

public class StartProbeTest extends Probe {
    @Test
    public void starts() {
        step("warm up", () -> { driver = start(base().setAppWaitActivity("*.MainActivity")); String a = driver.currentActivity(); driver.quit(); return a; });
        for (int i = 1; i <= 8; i++) {
            step("default " + i, () -> { driver = start(base()); String a = driver.currentActivity(); driver.quit(); return "ok " + a; });
            step("MainActivity " + i, () -> { driver = start(base().setAppWaitActivity("com.saucelabs.mydemoapp.android.view.activities.MainActivity")); String a = driver.currentActivity(); driver.quit(); return "ok " + a; });
        }
    }
}
