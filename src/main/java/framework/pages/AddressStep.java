package framework.pages;

import framework.data.Address;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Select;

public class AddressStep extends BasePage {
    private static final By COUNTRY = testId("country");
    private static final By POSTAL_CODE = testId("postal_code");
    private static final By HOUSE_NUMBER = testId("house_number");
    private static final By STREET = testId("street");
    private static final By CITY = testId("city");
    private static final By STATE = testId("state");
    private static final By NEXT = testId("proceed-3");

    AddressStep(WebDriver driver) {
        super(driver);
        visible(COUNTRY);
    }

    public PaymentStep fill(Address address) {
        new Select(visible(COUNTRY)).selectByValue(address.country());
        type(POSTAL_CODE, address.postalCode());
        type(HOUSE_NUMBER, address.houseNumber());
        // The shop looks the address up and fills street, city and state itself. Wait for it, then type ours.
        wait.until(d -> !d.findElement(STREET).getDomProperty("value").isEmpty());
        type(STREET, address.street());
        type(CITY, address.city());
        type(STATE, address.state());
        click(NEXT);
        return new PaymentStep(driver);
    }
}
