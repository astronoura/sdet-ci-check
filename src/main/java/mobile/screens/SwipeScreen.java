package mobile.screens;

import org.openqa.selenium.By;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.remote.AppiumWebElement;

import java.util.Map;

public class SwipeScreen extends BaseScreen {
    private static final By ITEM = AppiumBy.androidPredicateString("resource-id BEGINSWITH '__CAROUSEL_ITEM_'");

    public SwipeScreen() {
        visible(id("Swipe-screen"));
    }

    /** The title of the card that starts at the left edge. */
    public String currentTitle() {
        for (WebElement item : driver.findElements(ITEM)) {
            Rectangle r = item.getRect();
            if (r.getX() >= 0 && r.getX() < 100) {
                // The first TextView is the card's icon: icon fonts draw icons as characters.
                return item.findElements(By.className("android.widget.TextView")).stream()
                        .map(WebElement::getText)
                        .filter(t -> t.matches(".*\\p{L}.*"))
                        .findFirst().orElse("");
            }
        }
        return "";
    }

    public SwipeScreen swipeLeft() {
        String before = currentTitle();
        WebElement carousel = visible(bareId("Carousel"));
        driver.executeScript("mobile: swipeGesture", Map.of(
                "elementId", ((AppiumWebElement) carousel).getId(), "direction", "left", "percent", 0.75));
        wait.until(d -> !currentTitle().equals(before) && !currentTitle().isEmpty());
        return this;
    }

    public String findHidden() {
        driver.executeScript("mobile: scroll", Map.of(
                "strategy", "-android predicate string", "selector", "text == 'You found me!!!'"));
        return read(text("You found me!!!"));
    }
}
