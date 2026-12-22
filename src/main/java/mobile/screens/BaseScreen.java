package mobile.screens;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import mobile.Phone;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.Map;

public abstract class BaseScreen {
    protected final AndroidDriver driver = Phone.get();
    protected final WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

    protected static By id(String accessibilityId) {
        return AppiumBy.accessibilityId(accessibilityId);
    }

    /** Double quotes when the text has an apostrophe, like "Don't allow". */
    protected static By text(String text) {
        String quote = text.contains("'") ? "\"" : "'";
        return AppiumBy.androidPredicateString("text == " + quote + text + quote);
    }

    /** An id without the app's package, like the ones React Native's testID makes. */
    protected static By bareId(String resourceId) {
        return AppiumBy.androidPredicateString("resource-id == '" + resourceId + "'");
    }

    protected WebElement visible(By by) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    protected void tap(By by) {
        visible(by).click();
    }

    protected void type(By by, String value) {
        WebElement field = visible(by);
        field.clear();
        field.sendKeys(value);
    }

    protected String read(By by) {
        return visible(by).getText();
    }

    protected void closeKeyboard() {
        if (driver.isKeyboardShown()) {
            driver.hideKeyboard();
        }
    }

    protected boolean present(By by) {
        return !driver.findElements(by).isEmpty();
    }

    protected List<String> texts(By by) {
        return driver.findElements(by).stream().map(WebElement::getText).toList();
    }

    /** Swipes until the element is on the screen, or the list ends. */
    protected WebElement scrollTo(String accessibilityId) {
        driver.executeScript("mobile: scroll", Map.of("strategy", "accessibility id", "selector", accessibilityId));
        return visible(id(accessibilityId));
    }
}
