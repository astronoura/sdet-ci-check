package framework.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Select;

public class PaymentStep extends BasePage {
    private static final By METHOD = testId("payment-method");
    private static final By FINISH = testId("finish");
    private static final By SUCCESS = testId("payment-success-message");

    PaymentStep(WebDriver driver) {
        super(driver);
        visible(METHOD);
    }

    public String payCashOnDelivery() {
        new Select(visible(METHOD)).selectByValue("cash-on-delivery");
        click(FINISH);
        return text(SUCCESS);
    }
}
