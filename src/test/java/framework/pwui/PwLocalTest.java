package framework.pwui;

import com.microsoft.playwright.Page;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.io.IOException;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class PwLocalTest extends PwBaseTest {
    private LocalPage site;

    @BeforeClass(alwaysRun = true)
    public void startSite() throws IOException {
        site = new LocalPage();
    }

    @AfterClass(alwaysRun = true)
    public void stopSite() {
        site.close();
    }

    @Test(groups = "pw-local")
    public void waitsForTheButtonAndTheToast() {
        Page page = page();
        page.navigate(site.url());
        page.getByTestId("save").click();
        assertThat(page.getByTestId("status")).hasText(Pattern.compile("^Saved at\\s\\d+h$"));
        page.getByTestId("nav-cart").click();
        assertThat(page.getByTestId("status")).hasText("Cart closed");
    }
}
