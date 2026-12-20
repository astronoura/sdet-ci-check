package framework.mobileui;

import framework.mobile.LocationScreen;
import framework.mobile.PermissionDialog;
import org.testng.annotations.Test;

import java.util.Map;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

@Test(groups = "mobile")
public class PermissionTest extends MobileBaseTest {

    public void worksWithoutThePermission() {
        LocationScreen screen = products().header().openLocation();
        System.out.println("IN FRONT " + driver().getCurrentPackage());
        new PermissionDialog(driver()).deny();
        assertTrue(screen.isOpen());
        System.out.println("IN FRONT " + driver().getCurrentPackage());
    }

    public void showsWhereThePhoneIs() {
        driver().executeScript("mobile: setGeolocation", Map.of("latitude", 30.0444, "longitude", 31.2357));
        LocationScreen screen = products().header().openLocation();
        new PermissionDialog(driver()).allowWhileUsing();
        String latitude = screen.latitude();
        System.out.println("LATITUDE " + latitude);
        assertEquals(Double.parseDouble(latitude), 30.0444, 0.001);
    }
}
