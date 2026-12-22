package mobile.screens;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

/** A dialog that belongs to Android, not to the app: its ids start with android:id/. */
public class AndroidAlert extends BaseScreen {
    private static final By TITLE = AppiumBy.id("android:id/alertTitle");
    private static final By MESSAGE = AppiumBy.id("android:id/message");
    private static final By BUTTONS = AppiumBy.androidPredicateString("resource-id BEGINSWITH 'android:id/button'");

    public AndroidAlert() {
        visible(TITLE);
    }

    public static boolean isOpen(BaseScreen any) {
        return any.present(TITLE);
    }

    public String title() {
        return driver.findElement(TITLE).getText();
    }

    public String message() {
        return driver.findElement(MESSAGE).getText();
    }

    public List<String> buttons() {
        return driver.findElements(BUTTONS).stream().map(WebElement::getText).toList();
    }

    public void press(String button) {
        tap(AppiumBy.androidPredicateString("resource-id BEGINSWITH 'android:id/button' AND text == '" + button + "'"));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(TITLE));
    }
}
