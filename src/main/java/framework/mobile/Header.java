package framework.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

import java.util.List;

public class Header extends BaseScreen {
    private static final By CART = AppiumBy.accessibilityId("View cart");
    private static final By BADGE = id("cartTV");

    Header(AndroidDriver driver) {
        super(driver);
    }

    public int cartCount() {
        visible(CART);
        List<String> badge = texts(BADGE);
        return badge.isEmpty() ? 0 : Integer.parseInt(badge.getFirst());
    }

    void openCart() {
        tap(CART);
    }
}
