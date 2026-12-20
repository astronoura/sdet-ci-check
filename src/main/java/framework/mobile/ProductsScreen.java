package framework.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

import java.util.List;

public class ProductsScreen extends BaseScreen {
    private static final By LIST = id("productRV");
    private static final By TITLES = id("titleTV");
    private static final By PRICES = id("priceTV");
    private static final By SORT = id("sortIV");

    public ProductsScreen(AndroidDriver driver) {
        super(driver);
        visible(LIST);
    }

    public List<String> titles() {
        return texts(TITLES);
    }

    public List<Double> prices() {
        return texts(PRICES).stream().map(BaseScreen::money).toList();
    }

    public ProductsScreen sortBy(MobileSort sort) {
        tap(SORT);
        tap(id(sort.id));
        return new ProductsScreen(driver);
    }

    public ProductsScreen scrollToProduct(String title) {
        scrollTo("text == '" + title + "'");
        return this;
    }

    public ProductScreen open(String title) {
        scrollToProduct(title);
        tap(AppiumBy.androidClassChain("**/*[`text == '" + title + "'`]/<android.widget.ImageView"));
        return new ProductScreen(driver);
    }

    public CartScreen openCart() {
        header().openCart();
        return new CartScreen(driver);
    }
}
