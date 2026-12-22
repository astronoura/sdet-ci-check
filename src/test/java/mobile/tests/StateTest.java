package mobile.tests;

import io.appium.java_client.android.options.UiAutomator2Options;
import mobile.Phone;
import mobile.screens.DataScreen;
import mobile.screens.TabBar;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

/** What each place keeps through a background, a restart, a new session and a reinstall. */
public class StateTest extends BaseTest {

    private Map<String, String> readAll() {
        DataScreen data = new TabBar().data();
        Map<String, String> values = new LinkedHashMap<>();
        for (String tier : DataScreen.TIERS) {
            values.put(tier, data.stored(tier));
        }
        return values;
    }

    private void saveAll(String value) {
        DataScreen data = new TabBar().data();
        for (String tier : DataScreen.TIERS) {
            data.save(tier, value);
        }
    }

    private void restart(UiAutomator2Options options) {
        Phone.quit();
        Phone.start(options);
    }

    @Test(groups = "mobile")
    public void whatSurvives() {
        var driver = Phone.get();
        saveAll("v1");
        System.out.println("saved:        " + readAll());
        driver.runAppInBackground(Duration.ofSeconds(3));
        System.out.println("background:   " + readAll());
        driver.terminateApp(Phone.PACKAGE);
        driver.activateApp(Phone.PACKAGE);
        System.out.println("restart:      " + readAll());
        restart(Phone.defaults());
        System.out.println("new session:  " + readAll());
        saveAll("v2");
        restart(Phone.defaults().setNoReset(true));
        System.out.println("noReset:      " + readAll());
        restart(Phone.defaults().setFullReset(true));
        System.out.println("fullReset:    " + readAll());
    }
}
