package framework.grid;

import framework.config.Config;
import framework.ui.BaseTest;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;

/** Four browsers at once against a page that takes a few seconds, to see how a Grid shares its slots. */
@Test(groups = "grid")
public class SlotsTest extends BaseTest {
    private SlowSite site;
    private long start;

    @BeforeClass(alwaysRun = true)
    public void startSite() throws Exception {
        site = new SlowSite(System.getProperty("bindTo", "127.0.0.1"), Long.getLong("slowMillis", 3000));
        start = System.nanoTime();
    }

    @AfterClass(alwaysRun = true)
    public void stopSite() {
        site.close();
    }

    @Test(invocationCount = 4, threadPoolSize = 4)
    public void opensTheSlowPage() {
        String host = System.getProperty("siteHost", Config.get("grid").isBlank() ? "localhost" : "host.docker.internal");
        double hadBrowser = (System.nanoTime() - start) / 1e9;
        driver().get("http://" + host + ":" + site.port() + "/");
        System.out.printf("%s had a browser at %.1f s, done at %.1f s%n", Thread.currentThread().getName(), hadBrowser, (System.nanoTime() - start) / 1e9);
        assertEquals(driver().getTitle(), "Slow");
    }
}
