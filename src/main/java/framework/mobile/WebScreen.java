package framework.mobile;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

public class WebScreen extends BaseScreen {
    private static final String WEB = "WEBVIEW_com.saucelabs.mydemoapp.android";
    private static final By ADDRESS = id("urlET");
    private static final By GO = id("goBtn");

    WebScreen(AndroidDriver driver) {
        super(driver);
        visible(ADDRESS);
    }

    public WebScreen open(String url) {
        visible(ADDRESS).sendKeys(url);
        tap(GO);
        return this;
    }

    /** Goes into the page, reads its first heading, and always comes back to the app. */
    public String heading() {
        wait.until(d -> driver.getContextHandles().contains(WEB));
        driver.context(WEB);
        try {
            return text(By.cssSelector("h1"));
        } finally {
            driver.context("NATIVE_APP");
        }
    }
}
