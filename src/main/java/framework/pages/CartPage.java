package framework.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.math.BigDecimal;
import java.util.List;

public class CartPage extends BasePage {
    private static final By TITLES = testId("product-title");
    private static final By TOTAL = testId("cart-total");
    private static final By PROCEED = testId("proceed-1");

    CartPage(WebDriver driver) {
        super(driver);
        visible(PROCEED);
    }

    public List<String> productNames() {
        return driver.findElements(TITLES).stream().map(WebElement::getText).map(String::trim).toList();
    }

    public BigDecimal total() {
        return new BigDecimal(text(TOTAL).replace("$", ""));
    }

    public SignInStep proceedToCheckout() {
        click(PROCEED);
        return new SignInStep(driver);
    }
}
