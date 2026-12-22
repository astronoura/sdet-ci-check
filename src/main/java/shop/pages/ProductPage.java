package shop.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import shop.Config;

public class ProductPage extends BasePage {
    private static final By NAME = testId("product-name");
    private static final By ADD = testId("add-to-cart");
    private static final By OUT_OF_STOCK = testId("out-of-stock");

    public ProductPage(WebDriver driver) {
        super(driver);
    }

    public ProductPage open(String productId) {
        driver.get(Config.baseUrl() + "/product/" + productId);
        visible(NAME);
        return this;
    }

    public boolean canAddToCart() {
        return visible(ADD).isEnabled();
    }

    public String stockMessage() {
        return driver.findElements(OUT_OF_STOCK).isEmpty() ? "" : text(OUT_OF_STOCK);
    }
}
