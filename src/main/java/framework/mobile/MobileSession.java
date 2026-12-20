package framework.mobile;

import framework.FrameworkException;
import framework.config.Config;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;

import java.net.MalformedURLException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

/** The only place that knows how to start the app on a phone. */
public final class MobileSession {
    private MobileSession() {
    }

    static UiAutomator2Options options() {
        Path app = Path.of(Config.get("app")).toAbsolutePath();
        if (!Files.exists(app)) throw new FrameworkException("No app at " + app + ". Set it with -Dapp=...");
        return new UiAutomator2Options()
                .setApp(app.toString())
                .setAppWaitActivity("com.saucelabs.mydemoapp.android.view.activities.MainActivity")
                .setNewCommandTimeout(Duration.ofSeconds(60))
                .setLogcatFilterSpecs(List.of("AndroidRuntime:E", "*:S"));
    }

    public static AndroidDriver start() {
        String server = Config.get("appium");
        try {
            return new AndroidDriver(URI.create(server).toURL(), options());
        } catch (MalformedURLException | IllegalArgumentException e) {
            throw new FrameworkException("Setting \"appium\" is not a URL: \"" + server + "\"", e);
        }
    }
}
