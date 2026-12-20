package framework.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

public class ProductScreen extends BaseScreen {
    private static final By ADD = AppiumBy.accessibilityId("Tap to add product to cart");
    private static final By MORE = AppiumBy.accessibilityId("Increase item quantity");
    private static final By TITLE = id("productTV");
    private static final By QUANTITY = id("noTV");

    ProductScreen(AndroidDriver driver) {
        super(driver);
        visible(ADD);
    }

    public String title() {
        return text(TITLE);
    }

    public ProductScreen oneMore() {
        int before = Integer.parseInt(text(QUANTITY));
        tap(MORE);
        wait.until(d -> Integer.parseInt(text(QUANTITY)) == before + 1);
        return this;
    }

    public ProductScreen addToCart() {
        int before = header().cartCount();
        tap(ADD);
        wait.until(d -> header().cartCount() > before);
        return this;
    }

    public CartScreen openCart() {
        header().openCart();
        return new CartScreen(driver);
    }
}
