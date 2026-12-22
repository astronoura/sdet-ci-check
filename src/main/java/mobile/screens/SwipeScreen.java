package mobile.screens;

import org.openqa.selenium.By;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import io.appium.java_client.remote.AppiumWebElement;

import java.util.Map;

public class SwipeScreen extends BaseScreen {
    private static final By CARD = id("card");

    public SwipeScreen() {
        visible(id("Swipe-screen"));
    }

    /** The title of the card that starts at the left edge. */
    public String currentTitle() {
        for (WebElement card : driver.findElements(CARD)) {
            Rectangle r = card.getRect();
            if (r.getX() >= 0 && r.getX() < 100) {
                return card.findElement(By.className("android.widget.TextView")).getText();
            }
        }
        return "";
    }

    public SwipeScreen swipeLeft() {
        String before = currentTitle();
        WebElement card = visible(CARD);
        driver.executeScript("mobile: swipeGesture", Map.of(
                "elementId", ((AppiumWebElement) card).getId(), "direction", "left", "percent", 0.75));
        wait.until(d -> !currentTitle().equals(before) && !currentTitle().isEmpty());
        return this;
    }

    public String findHidden() {
        driver.executeScript("mobile: scroll", Map.of(
                "strategy", "-android predicate string", "selector", "text == 'You found me!!!'"));
        return read(text("You found me!!!"));
    }
}
