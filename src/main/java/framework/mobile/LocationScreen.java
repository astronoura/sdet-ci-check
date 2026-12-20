package framework.mobile;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

public class LocationScreen extends BaseScreen {
    private static final By START = id("startBtn");
    private static final By LATITUDE = id("latitudeTV");

    LocationScreen(AndroidDriver driver) {
        super(driver);
    }

    public boolean isOpen() {
        return visible(START).isDisplayed();
    }

    public String latitude() {
        wait.until(d -> !text(LATITUDE).isBlank());
        return text(LATITUDE);
    }
}
