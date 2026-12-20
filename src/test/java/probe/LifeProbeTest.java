package probe;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;
import org.openqa.selenium.ScreenOrientation;
import org.openqa.selenium.WebElement;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.Map;

public class LifeProbeTest extends Probe {
    static final By MENU = AppiumBy.accessibilityId("View menu");

    void openMenu(String item) {
        driver.findElement(MENU).click();
        wait(AppiumBy.androidPredicateString("text == '" + item + "'")).click();
    }

    @Test
    public void life() {
        step("session", () -> { driver = start(base()); return wait(id("productTV")).getText(); });
        step("open first product", () -> { driver.findElement(id("productIV")).click(); wait(id("cartBt")); return dump("product"); });
        step("add one", () -> { driver.findElement(id("cartBt")).click(); return wait(id("cartTV")).getText(); });
        step("landscape", () -> { driver.rotate(ScreenOrientation.LANDSCAPE); Thread.sleep(1500); return driver.getOrientation() + " " + dump("landscape") + " badge " + driver.findElements(id("cartTV")).stream().map(WebElement::getText).toList(); });
        step("cartBt in landscape", () -> driver.findElements(id("cartBt")).size());
        step("portrait", () -> { driver.rotate(ScreenOrientation.PORTRAIT); Thread.sleep(1500); return driver.getOrientation(); });
        step("background 3 s", () -> { driver.runAppInBackground(Duration.ofSeconds(3)); return driver.queryAppState(PKG) + " badge " + wait(id("cartTV")).getText(); });
        step("home button", () -> { driver.executeScript("mobile: backgroundApp", Map.of("seconds", -1)); Thread.sleep(800); return driver.queryAppState(PKG); });
        step("activate", () -> { driver.activateApp(PKG); return driver.queryAppState(PKG) + " badge " + wait(id("cartTV")).getText(); });
        step("stale element", () -> { WebElement bt = driver.findElement(id("cartBt")); driver.navigate().back(); wait(id("productRV")); return bt.getText(); });
        step("cart", () -> { driver.findElement(AppiumBy.accessibilityId("View cart")).click(); wait(id("totalPriceTV")); return dump("cart") + " " + driver.findElement(id("itemsTV")).getText() + " " + driver.findElement(id("totalPriceTV")).getText(); });
        step("remove item", () -> { driver.findElement(AppiumBy.accessibilityId("Removes product from cart")).click(); return "clicked"; });
        step("after remove", () -> { wait(id("shoppingBt")); return dump("empty-cart"); });
        step("terminate", () -> driver.terminateApp(PKG));
        step("state", () -> driver.queryAppState(PKG));
        step("restart", () -> { driver.activateApp(PKG); wait(id("productTV")); return driver.findElements(id("cartTV")).size() + " badges"; });
        step("geo, permission not granted", () -> { openMenu("Geo Location"); Thread.sleep(2500); return dump("permission") + " " + driver.getCurrentPackage(); });
        step("permission buttons", () -> driver.findElements(AppiumBy.className("android.widget.Button")).stream().map(WebElement::getText).toList());
        step("allow", () -> { driver.findElement(AppiumBy.androidPredicateString("text CONTAINS[c] 'while using'")).click(); Thread.sleep(1500); return dump("geo") + " " + driver.getCurrentPackage(); });
        step("webview screen", () -> { openMenu("WebView"); wait(id("urlET")); return "ok"; });
        step("keyboard after typing", () -> { driver.findElement(id("urlET")).sendKeys("https://astronoura.github.io/sdet-ci-check/"); return driver.isKeyboardShown(); });
        step("hide keyboard", () -> { driver.hideKeyboard(); return driver.isKeyboardShown(); });
        step("contexts before", () -> driver.getContextHandles());
        step("go", () -> { driver.findElement(id("goBtn")).click(); Thread.sleep(6000); return dump("web"); });
        step("contexts", () -> driver.getContextHandles());
        step("css in native", () -> driver.findElements(By.cssSelector("body")).size());
        step("switch", () -> { driver.context("WEBVIEW_" + PKG); return driver.getTitle() + " | " + driver.getCurrentUrl() + " | " + driver.findElements(By.cssSelector("body *")).size() + " elements"; });
        step("web text", () -> driver.findElement(By.cssSelector("body")).getText().lines().limit(6).toList());
        step("native id in web", () -> driver.findElement(AppiumBy.accessibilityId("View menu")));
        step("back to native", () -> { driver.context("NATIVE_APP"); return driver.findElement(MENU).isDisplayed(); });
        step("offline", () -> { driver.executeScript("mobile: setConnectivity", Map.of("wifi", false, "data", false)); Thread.sleep(1500); return driver.executeScript("mobile: getConnectivity"); });
        step("web while offline", () -> { openMenu("WebView"); wait(id("urlET")).sendKeys("https://astronoura.github.io/sdet-ci-check/?again"); driver.findElement(id("goBtn")).click(); Thread.sleep(4000); return dump("offline"); });
        step("online", () -> { driver.executeScript("mobile: setConnectivity", Map.of("wifi", true, "data", true)); Thread.sleep(1500); return driver.executeScript("mobile: getConnectivity"); });
        step("crash it", () -> { openMenu("Catalog"); wait(id("productRV")); driver.findElement(AppiumBy.androidClassChain("**/*[`text == 'Sauce Labs Backpack (green)'`]/<android.widget.ImageView")).click(); Thread.sleep(3000); return driver.queryAppState(PKG) + " " + driver.getCurrentPackage() + " " + dump("crashed"); });
        step("logcat", () -> driver.manage().logs().get("logcat").getAll().stream().map(e -> e.getMessage()).filter(l -> l.contains("AndroidRuntime")).limit(10).reduce("", (a, b) -> a + "\n" + b));
        step("session still alive", () -> { driver.activateApp(PKG); return wait(id("productTV")).getText(); });
        step("second crash, position 6", () -> { driver.findElement(id("sortIV")).click(); wait(id("nameDesCL")).click(); wait(id("productRV")); Thread.sleep(1500); return driver.findElements(id("titleTV")).stream().map(WebElement::getText).toList(); });
        step("quit", () -> { driver.quit(); return "ok"; });
    }
}
