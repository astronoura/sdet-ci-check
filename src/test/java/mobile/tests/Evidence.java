package mobile.tests;

import io.appium.java_client.android.AndroidDriver;
import mobile.Phone;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.logging.LogEntry;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Collectors;

/** Saves what the phone showed and logged, under target/mobile/<name>. */
public final class Evidence {
    private Evidence() {
    }

    public static Path save(String name, boolean withLog) {
        Path dir = Path.of("target", "mobile", name);
        if (!Phone.running()) {
            return dir;
        }
        AndroidDriver driver = Phone.get();
        try {
            Files.createDirectories(dir);
            Files.write(dir.resolve("screen.png"), driver.getScreenshotAs(OutputType.BYTES));
            Files.writeString(dir.resolve("page.xml"), driver.getPageSource());
            Files.writeString(dir.resolve("state.txt"),
                    "package " + driver.getCurrentPackage() + "\nactivity " + driver.currentActivity()
                            + "\napp state " + driver.queryAppState(Phone.PACKAGE) + "\n");
            if (withLog) {
                String log = driver.manage().logs().get("logcat").getAll().stream()
                        .map(LogEntry::getMessage).collect(Collectors.joining("\n"));
                Files.writeString(dir.resolve("logcat.txt"), log);
            }
        } catch (IOException | RuntimeException e) {
            System.out.println("evidence for " + name + " incomplete: " + e);
        }
        return dir;
    }
}
