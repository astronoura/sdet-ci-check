package probe;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import java.time.Duration;

public class ErrorProbeTest extends Probe {
    @Test
    public void errors() {
        step("no such apk", () -> start(new UiAutomator2Options().setApp("/tmp/nothing.apk")));
        step("wrong automation name", () -> { var o = base(); o.setCapability("appium:automationName", "UiAutomator3"); return start(o); });
        step("no automation name", () -> { var o = new org.openqa.selenium.MutableCapabilities(); o.setCapability("platformName", "Android"); o.setCapability("appium:app", java.nio.file.Path.of("app.apk").toAbsolutePath().toString()); return new AndroidDriver(java.net.URI.create("http://127.0.0.1:4723").toURL(), o); });
        step("no prefix", () -> { var o = new org.openqa.selenium.MutableCapabilities(); o.setCapability("platformName", "Android"); o.setCapability("automationName", "UiAutomator2"); return new AndroidDriver(java.net.URI.create("http://127.0.0.1:4723").toURL(), o); });
        step("noReset with fullReset", () -> start(base().setNoReset(true).setFullReset(true)));
        step("old /wd/hub path", () -> new AndroidDriver(java.net.URI.create("http://127.0.0.1:4723/wd/hub").toURL(), base()));
        step("wrong device name", () -> { driver = start(base().setDeviceName("Galaxy S99").setUdid("emulator-9999")); return "started"; });
        step("session 1", () -> { driver = start(base()); return wait(id("productTV")).getText(); });
        step("quit 1", () -> { driver.quit(); return "ok"; });
        step("session 2", () -> { driver = start(base()); return wait(id("productTV")).getText(); });
        step("grant test: geo", () -> { driver.findElement(AppiumBy.accessibilityId("View menu")).click(); wait(AppiumBy.androidPredicateString("text == 'Geo Location'")).click(); Thread.sleep(2000); String p = driver.getCurrentPackage(); if (p.contains("permission")) driver.findElement(AppiumBy.androidPredicateString("text CONTAINS[c] 'while using'")).click(); return p; });
        step("quit 2", () -> { driver.quit(); return "ok"; });
        step("session 3, default reset", () -> { driver = start(base()); wait(id("productTV")); driver.findElement(AppiumBy.accessibilityId("View menu")).click(); wait(AppiumBy.androidPredicateString("text == 'Geo Location'")).click(); Thread.sleep(2000); String p = driver.getCurrentPackage(); if (p.contains("permission")) driver.findElement(AppiumBy.androidPredicateString("text CONTAINS[c] 'while using'")).click(); return p; });
        step("quit 3", () -> { driver.quit(); return "ok"; });
        step("session 4, noReset", () -> { driver = start(base().setNoReset(true)); Thread.sleep(1500); String p = driver.getCurrentPackage() + " " + driver.currentActivity() + " " + dump("noreset"); driver.findElement(AppiumBy.accessibilityId("View menu")).click(); wait(AppiumBy.androidPredicateString("text == 'Geo Location'")).click(); Thread.sleep(2000); return p + " then " + driver.getCurrentPackage(); });
        step("quit 4", () -> { driver.quit(); return "ok"; });
        step("session 5, grants", () -> { driver = start(base().setAutoGrantPermissions(true)); wait(id("productTV")); driver.findElement(AppiumBy.accessibilityId("View menu")).click(); wait(AppiumBy.androidPredicateString("text == 'Geo Location'")).click(); Thread.sleep(2000); return driver.getCurrentPackage(); });
        AndroidDriver first = driver;
        step("session 6 while 5 is open", () -> { driver = start(base()); return wait(id("productTV")).getText(); });
        step("session 5 now", () -> first.findElement(id("productTV")).getText());
        step("implicit 5 and wait 3", () -> { driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5)); return new WebDriverWait(driver, Duration.ofSeconds(3)).until(ExpectedConditions.visibilityOfElementLocated(id("nothing"))); });
        step("quit 6", () -> { driver.quit(); return "ok"; });
        step("command timeout 5", () -> { driver = start(base().setNewCommandTimeout(Duration.ofSeconds(5))); wait(id("productTV")); Thread.sleep(9000); return driver.findElement(id("productTV")).getText(); });
        step("quit after timeout", () -> { driver.quit(); return "ok"; });
        step("chrome on the phone", () -> { var o = new UiAutomator2Options(); o.withBrowserName("Chrome"); driver = start(o); driver.get("https://astronoura.github.io/sdet-ci-check/"); return driver.getTitle(); });
        step("quit chrome", () -> { driver.quit(); return "ok"; });
    }
}
