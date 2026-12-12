package framework.flows;

import framework.data.Customer;
import framework.pages.HomePage;
import org.openqa.selenium.WebDriver;

/** Facade: one call for the whole guest checkout, built from the page objects. */
public final class GuestCheckout {
    private final WebDriver driver;

    public GuestCheckout(WebDriver driver) {
        this.driver = driver;
    }

    public String buy(String productName, Customer customer) {
        return new HomePage(driver).open()
                .openProduct(productName)
                .addToCart()
                .header().openCart()
                .proceedToCheckout()
                .continueAsGuest(customer)
                .fill(customer.address())
                .payCashOnDelivery();
    }
}
