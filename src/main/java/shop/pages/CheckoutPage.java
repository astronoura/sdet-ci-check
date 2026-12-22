package shop.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import shop.Config;

import java.math.BigDecimal;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** The four checkout steps: cart, sign in, address, payment. */
public class CheckoutPage extends BasePage {
    private static final By TITLES = testId("product-title");
    private static final By SUBTOTAL = testId("cart-subtotal");
    private static final By ECO = testId("cart-eco-discount");
    private static final By TOTAL = testId("cart-total");
    private static final By PROCEED_CART = testId("proceed-1");
    private static final By PROCEED_SIGNED_IN = testId("proceed-2");
    private static final By COUNTRY = testId("country");
    private static final By POSTAL_CODE = testId("postal_code");
    private static final By HOUSE_NUMBER = testId("house_number");
    private static final By CITY = testId("city");
    private static final By PROCEED_ADDRESS = testId("proceed-3");
    private static final By METHOD = testId("payment-method");
    private static final By FINISH = testId("finish");
    private static final By PAID = testId("payment-success-message");
    private static final By CONFIRMATION = By.id("order-confirmation");
    private static final Pattern INVOICE = Pattern.compile("INV-\\d+");

    public CheckoutPage(WebDriver driver) {
        super(driver);
    }

    /** Opens the checkout as a customer who logged in through the API, with a cart made through the API. */
    public CheckoutPage openAs(String token, String cartId) {
        driver.get(Config.baseUrl());
        ((JavascriptExecutor) driver).executeScript(
                "localStorage.setItem('auth-token', arguments[0]); sessionStorage.setItem('cart_id', arguments[1]);", token, cartId);
        driver.get(Config.baseUrl() + "/checkout");
        visible(PROCEED_CART);
        wait.until(d -> !d.findElements(TITLES).isEmpty());
        return this;
    }

    public List<String> productNames() {
        return driver.findElements(TITLES).stream().map(WebElement::getText).map(String::trim).toList();
    }

    public BigDecimal subtotal() { return money(SUBTOTAL); }
    public BigDecimal ecoDiscount() { return money(ECO); }
    public BigDecimal total() { return money(TOTAL); }

    private BigDecimal money(By locator) {
        return new BigDecimal(text(locator).replaceAll("[^0-9.]", ""));
    }

    /** Goes through the steps and pays cash on delivery. Returns the invoice number the page shows. */
    public String placeOrder(String country, String postcode, String houseNumber) {
        click(PROCEED_CART);
        click(PROCEED_SIGNED_IN);
        new Select(visible(COUNTRY)).selectByValue(country);
        type(POSTAL_CODE, postcode);
        type(HOUSE_NUMBER, houseNumber);
        // The page looks the address up and fills street, city and state. Wait for it.
        wait.until(d -> !d.findElement(CITY).getDomProperty("value").isEmpty());
        click(PROCEED_ADDRESS);
        new Select(visible(METHOD)).selectByValue("cash-on-delivery");
        click(FINISH);
        // The first Confirm only checks the payment. The second one places the order.
        visible(PAID);
        click(FINISH);
        String confirmation = visible(CONFIRMATION).getText();
        Matcher m = INVOICE.matcher(confirmation);
        if (!m.find()) {
            throw new IllegalStateException("No invoice number in: " + confirmation);
        }
        return m.group();
    }

    public String sessionCartId() {
        return (String) ((JavascriptExecutor) driver).executeScript("return sessionStorage.getItem('cart_id');");
    }
}
