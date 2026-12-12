package framework.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.math.BigDecimal;

public class ProductPage extends BasePage {
    private static final By NAME = testId("product-name");
    private static final By PRICE = testId("unit-price");
    private static final By ADD = testId("add-to-cart");

    ProductPage(WebDriver driver) {
        super(driver);
        visible(ADD);
    }

    public String name() {
        return text(NAME);
    }

    public BigDecimal price() {
        return new BigDecimal(text(PRICE));
    }

    public ProductPage addToCart() {
        int before = header().cartCount();
        click(ADD);
        wait.until(d -> header().cartCount() > before);
        return this;
    }
}
