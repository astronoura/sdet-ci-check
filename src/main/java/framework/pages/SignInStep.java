package framework.pages;

import framework.data.Customer;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

public class SignInStep extends BasePage {
    private static final By GUEST_TAB = By.linkText("Continue as Guest");
    private static final By EMAIL = testId("guest-email");
    private static final By FIRST_NAME = testId("guest-first-name");
    private static final By LAST_NAME = testId("guest-last-name");
    private static final By SUBMIT = testId("guest-submit");
    private static final By NEXT = testId("proceed-2-guest");
    private static final By ERRORS = By.cssSelector("[data-test$='-error']");

    SignInStep(WebDriver driver) {
        super(driver);
    }

    public SignInStep fillGuest(Customer customer) {
        click(GUEST_TAB);
        type(EMAIL, customer.email());
        type(FIRST_NAME, customer.firstName());
        type(LAST_NAME, customer.lastName());
        click(SUBMIT);
        return this;
    }

    public List<String> errors() {
        return driver.findElements(ERRORS).stream().filter(WebElement::isDisplayed).map(WebElement::getText).map(String::trim).toList();
    }

    public AddressStep continueAsGuest(Customer customer) {
        fillGuest(customer);
        click(NEXT);
        return new AddressStep(driver);
    }
}
