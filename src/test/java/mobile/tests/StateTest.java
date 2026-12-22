package mobile.tests;

import io.appium.java_client.android.options.UiAutomator2Options;
import mobile.Phone;
import mobile.screens.DataScreen;
import mobile.screens.TabBar;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** What each place keeps through a background, a restart, a new session and a reinstall. */
public class StateTest extends BaseTest {
    private static final String EMPTY = "— empty —";
    private static final String NOTHING = "— nothing saved yet —";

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
        assertEquals(readAll().values(), List.of("v1", "v1", "v1", "v1"));
        driver.runAppInBackground(Duration.ofSeconds(3));
        assertEquals(readAll().values(), List.of("v1", "v1", "v1", "v1"), "after 3 s in the background");
        driver.terminateApp(Phone.PACKAGE);
        driver.activateApp(Phone.PACKAGE);
        assertEquals(readAll().values(), List.of(EMPTY, "v1", "v1", "v1"), "after a restart");
        restart(Phone.defaults());
        assertEquals(readAll().values(), List.of(EMPTY, NOTHING, NOTHING, NOTHING), "new session, fast reset");
        saveAll("v2");
        restart(Phone.defaults().setNoReset(true));
        assertEquals(readAll().values(), List.of(EMPTY, "v2", "v2", "v2"), "new session, noReset");
        restart(Phone.defaults().setFullReset(true));
        assertEquals(readAll().values(), List.of(EMPTY, NOTHING, NOTHING, NOTHING), "new session, fullReset");
    }
}
