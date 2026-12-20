package framework.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.ExpectedConditions;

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
        long t = System.nanoTime();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".ngx-toastr")));
        System.out.printf("TOAST gone after %.1f s%n", (System.nanoTime() - t) / 1e9);
        click(testId("nav-cart"));
        return new CartPage(driver);
    }
}
