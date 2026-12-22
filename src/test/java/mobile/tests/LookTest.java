package mobile.tests;

import io.appium.java_client.AppiumBy;
import mobile.Phone;
import mobile.screens.TabBar;
import org.testng.annotations.Test;

/** Not a check: a tour that saves each screen's page source and picture. */
public class LookTest extends BaseTest {

    @Test(groups = "look")
    public void everyScreen() throws Exception {
        var driver = Phone.get();
        Thread.sleep(3000);
        Evidence.save("look/0-start", false);
        TabBar tabs = new TabBar();
        String[] bar = {"Webview", "Login", "Forms", "Swipe", "Drag", "Home"};
        int n = 1;
        for (String tab : bar) {
            tabs.open(tab);
            Thread.sleep(2500);
            Evidence.save("look/" + n++ + "-" + tab, false);
            if (tab.equals("Webview")) {
                System.out.println("contexts on Webview: " + driver.getContextHandles());
            }
        }
        tabs.open("Login");
        driver.findElement(AppiumBy.accessibilityId("button-sign-up-container")).click();
        Thread.sleep(1000);
        Evidence.save("look/" + n++ + "-SignUp", false);
        tabs.open("Menu");
        Thread.sleep(1500);
        Evidence.save("look/" + n++ + "-Menu", false);
        driver.findElement(AppiumBy.accessibilityId("side-menu-item-permissions")).click();
        Thread.sleep(2000);
        Evidence.save("look/" + n++ + "-Permissions", false);
        tabs.openFromMenu("data-management");
        Thread.sleep(2000);
        Evidence.save("look/" + n++ + "-Data", false);
        tabs.open("Forms");
        driver.findElement(AppiumBy.accessibilityId("button-Active")).click();
        Thread.sleep(1500);
        Evidence.save("look/" + n++ + "-Alert", false);
        System.out.println("alert text via switchTo: " + driver.switchTo().alert().getText());
    }
}
