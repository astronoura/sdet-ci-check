package probe;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Arrays;

abstract class Probe {
    static final String PKG = "com.saucelabs.mydemoapp.android";
    AndroidDriver driver;
    int n;

    interface Step { Object run() throws Exception; }

    Object step(String name, Step s) {
        long t = System.nanoTime();
        try {
            Object r = s.run();
            System.out.printf("STEP %-36s %6d ms  %s%n", name, (System.nanoTime() - t) / 1_000_000, String.valueOf(r).replace("\n", " / "));
            return r;
        } catch (Throwable e) {
            System.out.printf("STEP %-36s %6d ms  FAILED %s: %s%n", name, (System.nanoTime() - t) / 1_000_000, e.getClass().getSimpleName(),
                    String.valueOf(e.getMessage()).lines().filter(l -> !l.isBlank()).limit(3).reduce("", (a, b) -> a + " / " + b));
            return null;
        }
    }

    UiAutomator2Options base() { return new UiAutomator2Options().setApp(Path.of("app.apk").toAbsolutePath().toString()); }

    AndroidDriver start(UiAutomator2Options o) throws Exception { return new AndroidDriver(URI.create("http://127.0.0.1:4723").toURL(), o); }

    String dump(String name) throws Exception {
        Path out = Path.of("target", "mobile");
        Files.createDirectories(out);
        String f = getClass().getSimpleName() + String.format("-%02d-", ++n) + name;
        Files.writeString(out.resolve(f + ".xml"), driver.getPageSource());
        Files.write(out.resolve(f + ".png"), driver.getScreenshotAs(OutputType.BYTES));
        return f;
    }

    WebElement wait(By by) { return new WebDriverWait(driver, Duration.ofSeconds(15)).until(ExpectedConditions.visibilityOfElementLocated(by)); }
    static By id(String id) { return AppiumBy.id(id); }

    String median(By by, boolean one, int times) {
        long[] ms = new long[times];
        int size = 0;
        for (int i = 0; i < times; i++) {
            long t = System.nanoTime();
            if (one) { driver.findElement(by); size = 1; } else size = driver.findElements(by).size();
            ms[i] = (System.nanoTime() - t) / 1_000_000;
        }
        Arrays.sort(ms);
        return size + " found, median " + ms[times / 2] + " ms, " + ms[0] + " to " + ms[times - 1];
    }
}
