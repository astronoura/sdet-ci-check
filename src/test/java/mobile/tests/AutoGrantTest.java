package mobile.tests;

import io.appium.java_client.android.options.UiAutomator2Options;
import mobile.Phone;
import mobile.screens.PermissionsScreen;
import mobile.screens.TabBar;
import org.testng.annotations.Test;

import static org.testng.Assert.assertTrue;

public class AutoGrantTest extends BaseTest {

    @Override
    protected UiAutomator2Options options() {
        return Phone.defaults().setAutoGrantPermissions(true);
    }

    @Test(groups = "mobile")
    public void everythingAllowedBeforeTheTest() {
        PermissionsScreen screen = new TabBar().permissions();
        for (String p : new String[]{"camera", "microphone", "location", "photos"}) {
            System.out.println(p + " on: " + screen.on(p));
        }
        assertTrue(screen.on("camera"));
    }
}
