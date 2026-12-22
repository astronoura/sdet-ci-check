package mobile.tests;

import mobile.Phone;
import mobile.screens.AndroidAlert;
import mobile.screens.FormsScreen;
import mobile.screens.TabBar;
import org.testng.annotations.Test;


import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

public class FormsTest extends BaseTest {

    @Test(groups = "mobile")
    public void showsWhatITyped() {
        FormsScreen forms = new TabBar().forms().typeText("Hello Appium");
        assertEquals(forms.typed(), "Hello Appium");
    }

    @Test(groups = "mobile")
    public void keepsThirtyCharacters() {
        FormsScreen forms = new TabBar().forms().typeText("a".repeat(31));
        assertEquals(forms.typed().length(), 30);
    }

    @Test(groups = "mobile")
    public void switchChangesItsText() {
        FormsScreen forms = new TabBar().forms();
        assertFalse(forms.switchOn());
        assertEquals(forms.switchText(), "Click to turn the switch ON");
        forms.flipSwitch();
        assertTrue(forms.switchOn());
        assertEquals(forms.switchText(), "Click to turn the switch OFF");
    }

    @Test(groups = "mobile")
    public void dropdownKeepsMyChoice() {
        FormsScreen forms = new TabBar().forms().choose("Appium is awesome");
        assertEquals(forms.chosen(), "Appium is awesome");
    }

    @Test(groups = "mobile")
    public void activeButtonAsksThreeWays() {
        AndroidAlert alert = new TabBar().forms().tapActive();
        assertEquals(alert.title(), "This button is");
        assertEquals(alert.message(), "This button is active");
        System.out.println("buttons: " + alert.buttons());
        Phone.get().navigate().back();
        System.out.println("after Back, alert open: " + AndroidAlert.isOpen(alert));
        alert.press("Ask me later");
    }

    @Test(groups = "mobile")
    public void inactiveButtonDoesNothing() throws InterruptedException {
        FormsScreen forms = new TabBar().forms().tapInactive();
        Thread.sleep(1500);
        assertFalse(AndroidAlert.isOpen(forms));
    }
}
