package framework.mobileui;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.OutputType;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** What a failed test leaves behind: the screen, its tree, and the phone's log. */
final class Evidence {
    private Evidence() {
    }

    static void save(AndroidDriver driver, String name) {
        Path dir = Path.of("target", "mobile", name);
        try {
            Files.createDirectories(dir);
            Files.write(dir.resolve("screen.png"), driver.getScreenshotAs(OutputType.BYTES));
            Files.writeString(dir.resolve("screen.xml"), driver.getPageSource());
            StringBuilder log = new StringBuilder();
            driver.manage().logs().get("logcat").forEach(e -> log.append(e.getMessage()).append('\n'));
            Files.writeString(dir.resolve("logcat.txt"), log);
            String app = String.valueOf(driver.queryAppState("com.saucelabs.mydemoapp.android"));
            System.out.println("EVIDENCE " + dir + ", app: " + app);
            log.toString().lines().filter(l -> l.contains("AndroidRuntime")).limit(12).forEach(l -> System.out.println("LOGCAT " + l));
        } catch (IOException | RuntimeException e) {
            System.out.println("EVIDENCE failed: " + e);
        }
    }
}
