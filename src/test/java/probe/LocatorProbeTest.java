package probe;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.annotations.Test;

import java.util.Map;

public class LocatorProbeTest extends Probe {
    @Test
    public void locators() {
        step("session", () -> { driver = start(base()); wait(id("productRV")); Thread.sleep(3000); return "ok"; });
        String cls = "android.widget.TextView";
        for (int round = 1; round <= 2; round++) {
            String r = "r" + round + " ";
            step(r + "one: id", () -> median(id("productTV"), true, 21));
            step(r + "one: accessibility id", () -> median(AppiumBy.accessibilityId("View cart"), true, 21));
            step(r + "one: predicate", () -> median(AppiumBy.androidPredicateString("text == 'Products'"), true, 21));
            step(r + "one: class chain", () -> median(AppiumBy.androidClassChain("**/" + cls + "[`text == 'Products'`]"), true, 21));
            step(r + "one: UiSelector", () -> median(AppiumBy.androidUIAutomator("new UiSelector().text(\"Products\")"), true, 21));
            step(r + "one: xpath", () -> median(By.xpath("//" + cls + "[@text='Products']"), true, 21));
            step(r + "all titles: id", () -> median(id("titleTV"), false, 21));
            step(r + "all titles: predicate", () -> median(AppiumBy.androidPredicateString("resource-id ENDSWITH 'titleTV'"), false, 21));
            step(r + "all titles: xpath", () -> median(By.xpath("//*[contains(@resource-id,'titleTV')]"), false, 21));
        }
        step("picture from title, class chain", () -> driver.findElement(AppiumBy.androidClassChain("**/*[`text == 'Sauce Labs Backpack (green)'`]/<android.widget.ImageView")).getRect().getPoint());
        step("picture from title, xpath", () -> driver.findElement(By.xpath("//*[@text='Sauce Labs Backpack (green)']/preceding-sibling::android.widget.ImageView")).getRect().getPoint());
        step("wrong predicate", () -> driver.findElement(AppiumBy.androidPredicateString("text = = 'x'")));
        step("off screen product", () -> driver.findElements(AppiumBy.androidPredicateString("text CONTAINS 'T-Shirt'")).size());
        step("attributes", () -> { WebElement e = driver.findElement(AppiumBy.accessibilityId("View cart")); StringBuilder b = new StringBuilder(); for (String a : new String[]{"content-desc", "text", "class", "resource-id", "clickable", "enabled", "displayed", "bounds", "checked", "name", "className", "href"}) { String v; try { v = e.getAttribute(a); } catch (Exception x) { v = "!" + x.getClass().getSimpleName(); } b.append(a).append('=').append(v).append("; "); } return b; });
        String last = "Test.allTheThings() T-Shirt (yellow)";
        for (int i = 1; i <= 2; i++) {
            step("mobile: scroll to the last " + i, () -> driver.executeScript("mobile: scroll", Map.of("strategy", "-android predicate string", "selector", "text == '" + last + "'")));
            step("is it there", () -> driver.findElements(AppiumBy.androidPredicateString("text == '" + last + "'")).size());
            step("back to the top " + i, () -> { int k = 0; while (Boolean.TRUE.equals(driver.executeScript("mobile: scrollGesture", Map.of("direction", "up", "percent", 3.0))) && ++k < 10) ; return k + " more"; });
            step("UiScrollable to the last " + i, () -> driver.findElement(AppiumBy.androidUIAutomator("new UiScrollable(new UiSelector().scrollable(true)).scrollIntoView(new UiSelector().text(\"" + last + "\"))")).getText());
            step("back to the top " + i, () -> { int k = 0; while (Boolean.TRUE.equals(driver.executeScript("mobile: scrollGesture", Map.of("direction", "up", "percent", 3.0))) && ++k < 10) ; return k + " more"; });
        }
        step("scroll to nothing", () -> driver.executeScript("mobile: scroll", Map.of("strategy", "-android predicate string", "selector", "text == 'Nothing like this'")));
        step("quit", () -> { driver.quit(); return "ok"; });
    }
}
