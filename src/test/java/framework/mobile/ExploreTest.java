package framework.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.ScreenOrientation;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterClass;
import org.testng.annotations.Test;

import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;

public class ExploreTest {
    static final String PKG = "com.saucelabs.mydemoapp.android";
    AndroidDriver driver;
    Path out = Path.of("target", "mobile");
    int n;

    interface Step { Object run() throws Exception; }

    void step(String name, Step s) {
        long t = System.nanoTime();
        try {
            Object r = s.run();
            System.out.printf("STEP %-34s %6d ms  %s%n", name, (System.nanoTime() - t) / 1_000_000, String.valueOf(r).replace("\n", " / "));
        } catch (Throwable e) {
            System.out.printf("STEP %-34s %6d ms  FAILED %s: %s%n", name, (System.nanoTime() - t) / 1_000_000, e.getClass().getSimpleName(),
                    String.valueOf(e.getMessage()).lines().limit(3).reduce("", (a, b) -> a + " / " + b));
        }
    }

    Object dump(String name) throws Exception {
        Files.createDirectories(out);
        String f = String.format("%02d-%s", ++n, name);
        Files.writeString(out.resolve(f + ".xml"), driver.getPageSource());
        Files.write(out.resolve(f + ".png"), driver.getScreenshotAs(OutputType.BYTES));
        return f;
    }

    WebElement wait(By by) { return new WebDriverWait(driver, Duration.ofSeconds(15)).until(ExpectedConditions.visibilityOfElementLocated(by)); }
    By id(String id) { return AppiumBy.id(PKG + ":id/" + id); }

    Object time(By by, int times) {
        long t = System.nanoTime();
        int size = 0;
        for (int i = 0; i < times; i++) size = driver.findElements(by).size();
        return size + " found, " + (System.nanoTime() - t) / 1_000_000 / times + " ms each, over " + times;
    }

    @Test
    public void explore() {
        step("session", () -> {
            var options = new UiAutomator2Options().setDeviceName("emulator").setApp(Path.of("app.apk").toAbsolutePath().toString());
            driver = new AndroidDriver(URI.create("http://127.0.0.1:4723").toURL(), options);
            return driver.getCapabilities().asMap().keySet();
        });
        if (driver == null) throw new AssertionError("no session");
        step("activity right after start", () -> driver.currentActivity());
        step("dump at start", () -> dump("start"));
        step("wait for products", () -> wait(id("productTV")).getText());
        step("activity", () -> driver.currentActivity());
        step("dump home", () -> dump("home"));
        step("titles", () -> driver.findElements(id("titleTV")).stream().map(WebElement::getText).toList());
        step("prices", () -> driver.findElements(id("priceTV")).stream().map(WebElement::getText).toList());
        step("short id", () -> driver.findElements(AppiumBy.id("titleTV")).size());
        step("By.id short", () -> driver.findElements(By.id("titleTV")).size());
        step("time: accessibility id", () -> time(AppiumBy.accessibilityId("Displays all products of catalog"), 20));
        step("time: id", () -> time(id("titleTV"), 20));
        step("time: uiautomator", () -> time(AppiumBy.androidUIAutomator("new UiSelector().resourceId(\"" + PKG + ":id/titleTV\")"), 20));
        step("time: xpath by id", () -> time(By.xpath("//*[@resource-id='" + PKG + ":id/titleTV']"), 20));
        step("time: xpath by text", () -> time(By.xpath("//android.widget.TextView[@text='Products']"), 20));
        step("css selector", () -> driver.findElements(By.cssSelector("#titleTV")).size());
        step("missing element", () -> driver.findElement(id("nothing")));
        step("missing with wait", () -> new WebDriverWait(driver, Duration.ofSeconds(3)).until(ExpectedConditions.visibilityOfElementLocated(id("nothing"))));
        step("find Onesie without scroll", () -> driver.findElements(AppiumBy.androidUIAutomator("new UiSelector().textContains(\"T-Shirt\")")).size());
        step("UiScrollable", () -> driver.findElement(AppiumBy.androidUIAutomator("new UiScrollable(new UiSelector().scrollable(true)).scrollIntoView(new UiSelector().resourceId(\"" + PKG + ":id/socialLL\"))")).getAttribute("resource-id"));
        step("dump scrolled", () -> dump("scrolled"));
        step("titles after scroll", () -> driver.findElements(id("titleTV")).stream().map(WebElement::getText).toList());
        step("scrollGesture up", () -> driver.executeScript("mobile: scrollGesture", Map.of("left", 100, "top", 600, "width", 600, "height", 1000, "direction", "up", "percent", 3.0)));
        step("open sort", () -> { driver.findElement(id("sortIV")).click(); wait(id("nameDesCL")); return dump("sort"); });
        step("sort price desc", () -> { driver.findElement(id("priceDesCL")).click(); wait(id("productRV")); return driver.findElements(id("priceTV")).stream().map(WebElement::getText).toList(); });
        step("prices 1 s later", () -> { Thread.sleep(1000); return driver.findElements(id("priceTV")).stream().map(WebElement::getText).toList(); });
        step("click first picture", () -> { driver.findElement(id("productIV")).click(); wait(id("cartBt")); return dump("product"); });
        step("cartBt text", () -> driver.findElement(id("cartBt")).getText());
        step("plus and add", () -> { driver.findElement(AppiumBy.accessibilityId("Increase item quantity")).click(); String q = driver.findElement(id("noTV")).getText(); driver.findElement(id("cartBt")).click(); return "quantity " + q; });
        step("badge", () -> driver.findElement(id("cartTV")).getText());
        step("open cart", () -> { driver.findElement(id("cartRL")).click(); wait(id("totalPriceTV")); return dump("cart"); });
        step("cart", () -> driver.findElement(id("itemsTV")).getText() + " | " + driver.findElement(id("totalPriceTV")).getText() + " | " + driver.findElement(id("cartBt")).getText());
        step("stale?", () -> { WebElement old = driver.findElement(id("totalPriceTV")); driver.navigate().back(); Thread.sleep(800); return old.getText(); });
        step("activity after back", () -> { dump("back"); return driver.currentActivity(); });
        step("background 3 s", () -> { driver.runAppInBackground(Duration.ofSeconds(3)); return driver.queryAppState(PKG); });
        step("after background", () -> dump("after-background"));
        step("landscape", () -> { driver.rotate(ScreenOrientation.LANDSCAPE); Thread.sleep(1500); dump("landscape"); return driver.getOrientation(); });
        step("portrait", () -> { driver.rotate(ScreenOrientation.PORTRAIT); Thread.sleep(1000); return driver.getOrientation(); });
        step("badge before restart", () -> driver.findElement(id("cartTV")).getText());
        step("terminate", () -> driver.terminateApp(PKG));
        step("find in closed app", () -> driver.findElement(id("productTV")).getText());
        step("activate", () -> { driver.activateApp(PKG); wait(id("productTV")); return driver.queryAppState(PKG); });
        step("badge after restart", () -> driver.findElements(id("cartTV")).stream().map(WebElement::getText).toList());
        step("menu", () -> { driver.findElement(id("menuIV")).click(); wait(id("itemTV")); dump("menu"); return driver.findElements(id("itemTV")).stream().map(WebElement::getText).toList(); });
        step("webview screen", () -> { driver.findElement(AppiumBy.androidUIAutomator("new UiSelector().text(\"WebView\")")).click(); wait(id("urlET")); return dump("web-address"); });
        step("bad address", () -> { driver.findElement(id("urlET")).sendKeys("hello"); driver.findElement(id("goBtn")).click(); Thread.sleep(800); dump("bad-address"); return driver.findElements(id("urlErrorTV")).stream().map(WebElement::getText).toList(); });
        step("open address", () -> { WebElement e = driver.findElement(id("urlET")); e.clear(); e.sendKeys("https://example.com"); driver.findElement(id("goBtn")).click(); wait(id("webView")); Thread.sleep(4000); return dump("web-view"); });
        step("contexts", () -> driver.getContextHandles());
        step("native find in web", () -> driver.findElements(AppiumBy.androidUIAutomator("new UiSelector().textContains(\"Example Domain\")")).size());
        step("switch to web", () -> { String web = driver.getContextHandles().stream().filter(c -> c.startsWith("WEBVIEW")).findFirst().orElseThrow(); driver.context(web); return driver.findElement(By.cssSelector("h1")).getText(); });
        step("back to native", () -> { driver.context("NATIVE_APP"); return driver.getContext(); });
        step("geo", () -> { driver.findElement(id("menuIV")).click(); wait(id("itemTV")); driver.findElement(AppiumBy.androidUIAutomator("new UiSelector().textContains(\"Geo\")")).click(); Thread.sleep(2000); return dump("geo"); });
    }

    @AfterClass(alwaysRun = true)
    public void quit() { if (driver != null) step("quit", () -> { driver.quit(); return "ok"; }); }
}
