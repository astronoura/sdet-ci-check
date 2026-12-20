package probe;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;

public class WebProbeTest extends Probe {
    static final By MENU = AppiumBy.accessibilityId("View menu");

    void openWeb(String url) {
        driver.findElement(MENU).click();
        wait(AppiumBy.androidPredicateString("text == 'WebView'")).click();
        wait(id("urlET")).sendKeys(url);
        driver.findElement(id("goBtn")).click();
    }

    @Test
    public void web() {
        step("session", () -> { driver = start(base().setLogcatFilterSpecs(List.of("AndroidRuntime:E", "*:S"))); return wait(id("productTV")).getText(); });
        for (String u : List.of("https://astronoura.github.io/sdet-ci-check/", "https://my-site.com", "https://example.com/a/", "https://127.0.0.1:8080"))
            step("address " + u, () -> { openWeb(u); Thread.sleep(800); return driver.findElements(id("urlErrorTV")).size() == 1 ? "refused" : "accepted"; });
        step("open appium.io", () -> { openWeb("https://appium.io"); wait(AppiumBy.className("android.webkit.WebView")); return driver.getContextHandles(); });
        step("contexts 5 s later", () -> { Thread.sleep(5000); return driver.getContextHandles() + " " + dump("web"); });
        step("css in native", () -> driver.findElements(By.cssSelector("h1")).size());
        step("switch", () -> { driver.context("WEBVIEW_" + PKG); return driver.getTitle() + " | " + driver.getCurrentUrl(); });
        step("h1", () -> driver.findElement(By.cssSelector("h1")).getText());
        step("native id in web", () -> driver.findElement(MENU).isDisplayed());
        step("context now", () -> driver.getContext());
        step("back to native", () -> { driver.context("NATIVE_APP"); return driver.findElement(MENU).isDisplayed(); });
        step("offline", () -> driver.executeScript("mobile: setConnectivity", Map.of("wifi", false, "data", false)));
        step("web while offline", () -> { openWeb("https://appium.io"); Thread.sleep(4000); return dump("offline") + " " + driver.findElements(id("errorTV")).stream().map(e -> e.getText()).toList(); });
        step("online", () -> driver.executeScript("mobile: setConnectivity", Map.of("wifi", true, "data", true)));
        step("to catalog", () -> { driver.findElement(MENU).click(); wait(AppiumBy.androidPredicateString("text == 'Catalog'")).click(); wait(id("productRV")); return "ok"; });
        step("crash it", () -> { driver.findElement(AppiumBy.androidClassChain("**/*[`text == 'Sauce Labs Backpack (green)'`]/<android.widget.ImageView")).click(); Thread.sleep(12000); return driver.queryAppState(PKG) + " " + driver.getCurrentPackage() + " " + dump("crashed"); });
        step("logcat, filtered", () -> { var all = driver.manage().logs().get("logcat").getAll(); return all.size() + " lines" + all.stream().map(e -> "\n" + e.getMessage()).limit(9).reduce("", String::concat); });
        step("sort, then open the 7th", () -> { driver.activateApp(PKG); wait(id("productRV")); driver.executeScript("mobile: scroll", Map.of("strategy", "-android predicate string", "selector", "text == 'Sauce Labs Bolt T-Shirt'")); return driver.findElements(id("titleTV")).stream().map(e -> e.getText()).toList(); });
        step("quit", () -> { driver.quit(); return "ok"; });
        step("chrome on the phone", () -> { var o = new io.appium.java_client.android.options.UiAutomator2Options(); o.withBrowserName("Chrome"); driver = start(o); driver.get("https://appium.io"); return driver.getTitle(); });
        step("quit chrome", () -> { driver.quit(); return "ok"; });
    }
}
