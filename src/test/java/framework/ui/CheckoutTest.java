package framework.ui;

import framework.data.Customer;
import framework.flows.GuestCheckout;
import framework.pages.HomePage;
import framework.pages.SignInStep;
import org.testng.annotations.Test;

import java.util.List;

import static org.testng.Assert.assertEquals;

public class CheckoutTest extends BaseTest {
    @Test(groups = "ui")
    public void guestCanPayCashOnDelivery() {
        String message = new GuestCheckout(driver()).buy(InStock.firstPage(1).get(0), Customer.builder().build());
        assertEquals(message, "Payment was successful");
    }

    @Test(groups = "ui")
    public void guestNeedsAName() {
        Customer noName = Customer.builder().firstName("").lastName("").build();
        SignInStep step = new HomePage(driver()).open()
                .openProduct(InStock.firstPage(1).get(0)).addToCart()
                .header().openCart()
                .proceedToCheckout()
                .fillGuest(noName);
        assertEquals(step.errors(), List.of("First name is required", "Last name is required"));
    }
}
