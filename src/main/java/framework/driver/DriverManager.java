package framework.driver;

import framework.FrameworkException;
import framework.config.Config;
import org.openqa.selenium.WebDriver;

/** One browser per thread, so tests can run in parallel. Not a singleton. */
public final class DriverManager {
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverManager() {
    }

    public static void start() {
        if (DRIVER.get() != null) throw new FrameworkException("A browser is already open on thread " + Thread.currentThread().getName());
        DRIVER.set(DriverFactory.create(Browser.from(Config.get("browser")), Config.getBoolean("headless")));
    }

    public static WebDriver driver() {
        WebDriver driver = DRIVER.get();
        if (driver == null) throw new FrameworkException("No browser on thread " + Thread.currentThread().getName() + ": call DriverManager.start() first");
        return driver;
    }

    public static void quit() {
        WebDriver driver = DRIVER.get();
        if (driver == null) return;
        try {
            driver.quit();
        } finally {
            DRIVER.remove();
        }
    }
}
