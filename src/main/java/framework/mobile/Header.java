package framework.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

import java.util.List;

public class Header extends BaseScreen {
    private static final By CART = AppiumBy.accessibilityId("View cart");
    private static final By MENU = AppiumBy.accessibilityId("View menu");
    private static final By BADGE = id("cartTV");

    Header(AndroidDriver driver) {
        super(driver);
    }

    public int cartCount() {
        visible(CART);
        List<String> badge = texts(BADGE);
        return badge.isEmpty() ? 0 : Integer.parseInt(badge.getFirst());
    }

    public LocationScreen openLocation() {
        openFromMenu("Geo Location");
        return new LocationScreen(driver);
    }

    public WebScreen openWeb() {
        openFromMenu("WebView");
        return new WebScreen(driver);
    }

    private void openFromMenu(String item) {
        tap(MENU);
        tap(AppiumBy.androidPredicateString("text == '" + item + "'"));
    }

    void openCart() {
        tap(CART);
    }
}
