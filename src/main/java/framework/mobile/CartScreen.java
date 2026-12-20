package framework.mobile;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

public class CartScreen extends BaseScreen {
    private static final By TOTAL = id("totalPriceTV");
    private static final By ITEMS = id("itemsTV");

    CartScreen(AndroidDriver driver) {
        super(driver);
        visible(TOTAL);
    }

    public double total() {
        return money(text(TOTAL));
    }

    public String items() {
        return text(ITEMS);
    }
}
