package framework.driver;

import framework.FrameworkException;
import framework.config.Config;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.MalformedURLException;
import java.net.URI;
import java.time.Duration;

/** Factory: the only place that knows how to make each browser, on this PC or on a Grid. */
public final class DriverFactory {
    private static final Logger LOG = LoggerFactory.getLogger(DriverFactory.class);

    private DriverFactory() {
    }

    public static WebDriver create(Browser browser, boolean headless) {
        return create(browser, headless, Config.get("grid"));
    }

    public static WebDriver create(Browser browser, boolean headless, String grid) {
        MutableCapabilities options = switch (browser) {
            case CHROME -> {
                ChromeOptions o = new ChromeOptions();
                o.addArguments("--window-size=1366,900");
                if (headless) o.addArguments("--headless=new");
                yield o;
            }
            case EDGE -> {
                EdgeOptions o = new EdgeOptions();
                o.addArguments("--window-size=1366,900");
                if (headless) o.addArguments("--headless=new");
                yield o;
            }
            case FIREFOX -> {
                FirefoxOptions o = new FirefoxOptions();
                o.addArguments("-width=1366", "-height=900");
                if (headless) o.addArguments("-headless");
                yield o;
            }
        };
        WebDriver driver;
        if (grid.isBlank()) {
            LOG.info("Starting {} on this PC (headless: {})", browser, headless);
            driver = switch (browser) {
                case CHROME -> new ChromeDriver((ChromeOptions) options);
                case EDGE -> new EdgeDriver((EdgeOptions) options);
                case FIREFOX -> new FirefoxDriver((FirefoxOptions) options);
            };
        } else {
            LOG.info("Asking the Grid at {} for {}", grid, browser);
            try {
                driver = new RemoteWebDriver(URI.create(grid).toURL(), options);
            } catch (MalformedURLException | IllegalArgumentException e) {
                throw new FrameworkException("Setting \"grid\" is not a URL: \"" + grid + "\"", e);
            }
        }
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(Config.getInt("pageLoadSeconds")));
        return driver;
    }
}
