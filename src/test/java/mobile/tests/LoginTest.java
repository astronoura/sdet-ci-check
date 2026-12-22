package mobile.tests;

import mobile.screens.AndroidAlert;
import mobile.screens.LoginScreen;
import mobile.screens.TabBar;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.List;

import static org.testng.Assert.assertEquals;

public class LoginTest extends BaseTest {
    private static final String EMAIL = "Please enter a valid email address";
    private static final String PASSWORD = "Please enter at least 8 characters";
    private static final String SAME = "Please enter the same password";

    @DataProvider
    public Object[][] badInput() {
        return new Object[][]{
                {"both empty", "", "", List.of(EMAIL, PASSWORD)},
                {"no at sign", "test.example.com", "secret123", List.of(EMAIL)},
                {"one-letter ending", "test@example.c", "secret123", List.of(EMAIL)},
                {"space in front", " test@example.com", "secret123", List.of(EMAIL)},
                {"seven characters", "test@example.com", "secret1", List.of(PASSWORD)},
        };
    }

    @Test(groups = "mobile", dataProvider = "badInput")
    public void refusesBadInput(String name, String email, String password, List<String> expected) {
        LoginScreen login = new TabBar().login().logIn(email, password);
        assertEquals(login.errors(), expected, name);
    }

    @Test(groups = "mobile")
    public void logsIn() {
        new TabBar().login().logIn("test@example.com", "secret12");
        AndroidAlert alert = new AndroidAlert();
        assertEquals(alert.title(), "Success");
        assertEquals(alert.message(), "You are logged in!");
        alert.press("OK");
    }

    @Test(groups = "mobile")
    public void eightSpacesAreAPassword() {
        new TabBar().login().logIn("test@example.com", "        ");
        assertEquals(new AndroidAlert().title(), "Success");
    }

    @Test(groups = "mobile")
    public void signUpNeedsTheSamePassword() {
        LoginScreen login = new TabBar().login().signUpForm().signUp("test@example.com", "secret12", "secret13");
        assertEquals(login.errors(), List.of(SAME));
    }

    @Test(groups = "mobile")
    public void signsUp() {
        new TabBar().login().signUpForm().signUp("test@example.com", "secret12", "secret12");
        AndroidAlert alert = new AndroidAlert();
        assertEquals(alert.title(), "Signed Up!");
        assertEquals(alert.message(), "You successfully signed up!");
        alert.press("OK");
    }

    @Test(groups = "mobile")
    public void errorStaysUntilTheNextTap() {
        LoginScreen login = new TabBar().login().logIn("test.example.com", "secret12");
        assertEquals(login.errors(), List.of(EMAIL));
        login.typeEmail("test@example.com");
        assertEquals(login.errorsNow(), List.of(EMAIL), "after fixing the email, before tapping");
    }
}
