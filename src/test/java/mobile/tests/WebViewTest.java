package mobile.tests;

import mobile.Phone;
import mobile.screens.TabBar;
import mobile.screens.WebViewScreen;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class WebViewTest extends BaseTest {

    @Test(groups = "mobile")
    public void readsThePageInside() {
        WebViewScreen web = new TabBar().webView();
        long t0 = System.nanoTime();
        String title = web.pageTitle();
        System.out.printf("title after %d ms: %s%n", (System.nanoTime() - t0) / 1_000_000, title);
        assertTrue(title.contains("WebdriverIO"), title);
        assertEquals(Phone.get().getContext(), "NATIVE_APP");
    }
}
