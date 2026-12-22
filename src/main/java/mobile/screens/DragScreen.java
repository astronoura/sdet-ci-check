package mobile.screens;

import io.appium.java_client.remote.AppiumWebElement;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;

import java.util.List;
import java.util.Map;

public class DragScreen extends BaseScreen {
    public static final List<String> PIECES = List.of("l1", "c1", "r1", "l2", "c2", "r2", "l3", "c3", "r3");

    public DragScreen() {
        visible(id("Drag-drop-screen"));
    }

    /** Drags piece "l1" onto the place "drop-l1", or any other place. */
    public DragScreen drag(String piece, String place) {
        WebElement from = visible(id("drag-" + piece));
        Rectangle to = visible(id("drop-" + place)).getRect();
        driver.executeScript("mobile: dragGesture", Map.of(
                "elementId", ((AppiumWebElement) from).getId(),
                "endX", to.getX() + to.getWidth() / 2,
                "endY", to.getY() + to.getHeight() / 2));
        return this;
    }

    public DragScreen solve() {
        PIECES.forEach(p -> drag(p, p));
        return this;
    }

    public int piecesLeft() {
        return (int) PIECES.stream().filter(p -> present(id("drag-" + p))).count();
    }

    public boolean solved() {
        return present(text("Congratulations"));
    }

    public DragScreen retry() {
        tap(id("button-Retry"));
        visible(id("drag-l1"));
        return this;
    }
}
