package mobile.screens;

import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.Set;

/** The app's built-in browser. Its page is a second context next to NATIVE_APP. */
public class WebViewScreen extends BaseScreen {

    public WebViewScreen() {
        visible(id("Webview"));
    }

    public String webContext() {
        return new WebDriverWait(driver, Duration.ofSeconds(30)).until(d -> {
            Set<String> all = driver.getContextHandles();
            return all.stream().filter(c -> c.startsWith("WEBVIEW")).findFirst().orElse(null);
        });
    }

    /** Switches into the page, reads its title once it has one, and comes back. */
    public String pageTitle() {
        String web = webContext();
        driver.context(web);
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(30)).until(d -> {
                String title = d.getTitle();
                return title == null || title.isBlank() ? null : title;
            });
        } finally {
            driver.context("NATIVE_APP");
        }
    }
}
