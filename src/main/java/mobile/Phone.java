package mobile;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;

import java.net.MalformedURLException;
import java.net.URI;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

/** One Appium session per thread. Tests, screens and the evidence listener all ask here. */
public final class Phone {
    public static final String PACKAGE = "com.wdiodemoapp";
    private static final ThreadLocal<AndroidDriver> DRIVER = new ThreadLocal<>();

    private Phone() {
    }

    public static UiAutomator2Options defaults() {
        // Only crashes and the app's own JavaScript log: unfiltered, 10,000 lines cover a few seconds.
        return new UiAutomator2Options()
                .setApp(Path.of(Config.app()).toAbsolutePath().toString())
                .setNewCommandTimeout(Duration.ofSeconds(60))
                .amend("appium:logcatFilterSpecs", List.of("AndroidRuntime:E", "ReactNativeJS:V", "*:S"));
    }

    public static AndroidDriver start(UiAutomator2Options options) {
        long t0 = System.nanoTime();
        try {
            AndroidDriver driver = new AndroidDriver(URI.create(Config.appium()).toURL(), options);
            DRIVER.set(driver);
            System.out.printf("session %s started in %d ms%n", driver.getSessionId(), (System.nanoTime() - t0) / 1_000_000);
            return driver;
        } catch (MalformedURLException e) {
            throw new IllegalStateException("Bad Appium address: " + Config.appium(), e);
        }
    }

    public static AndroidDriver get() {
        AndroidDriver driver = DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException("No session on this thread");
        }
        return driver;
    }

    public static boolean running() {
        return DRIVER.get() != null;
    }

    public static void quit() {
        AndroidDriver driver = DRIVER.get();
        try {
            if (driver != null) {
                driver.quit();
            }
        } catch (RuntimeException e) {
            System.out.println("quit failed: " + e.getClass().getSimpleName());
        } finally {
            DRIVER.remove();
        }
    }
}
