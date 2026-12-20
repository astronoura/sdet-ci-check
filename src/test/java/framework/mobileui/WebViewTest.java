package framework.mobileui;

import framework.mobile.WebScreen;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;

@Test(groups = "mobile")
public class WebViewTest extends MobileBaseTest {

    public void opensAPage() {
        WebScreen web = products().header().openWeb().open("https://www.selenium.dev");
        String heading = web.heading();
        System.out.println("HEADING " + heading);
        assertFalse(heading.isBlank());
        assertEquals(driver().getContext(), "NATIVE_APP");
    }
}
