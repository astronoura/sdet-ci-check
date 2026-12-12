package framework.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/** The top bar every page shares: a component, not a page. */
public class HeaderComponent extends BasePage {
    HeaderComponent(WebDriver driver) {
        super(driver);
    }

    public int cartCount() {
        List<WebElement> badge = driver.findElements(testId("cart-quantity"));
        return badge.isEmpty() ? 0 : Integer.parseInt(badge.get(0).getText().trim());
    }

    public CartPage openCart() {
        click(testId("nav-cart"));
        return new CartPage(driver);
    }
}
