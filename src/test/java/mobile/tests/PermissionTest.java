package mobile.tests;

import mobile.Phone;
import mobile.screens.PermissionsScreen;
import mobile.screens.TabBar;
import org.testng.annotations.Test;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

public class PermissionTest extends BaseTest {

    @Test(groups = "mobile")
    public void cameraRefused() {
        PermissionsScreen screen = new TabBar().permissions().flip("camera");
        screen.waitForSystemDialog();
        System.out.println("package with the dialog open: " + Phone.get().getCurrentPackage());
        screen.answer("Don't allow");
        assertFalse(screen.on("camera"));
    }

    @Test(groups = "mobile")
    public void cameraAllowed() {
        PermissionsScreen screen = new TabBar().permissions().flip("camera").answer("While using the app");
        assertTrue(screen.on("camera"));
    }
}
