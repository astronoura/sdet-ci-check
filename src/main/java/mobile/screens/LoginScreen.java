package mobile.screens;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

import java.util.List;

public class LoginScreen extends BaseScreen {
    private static final By EMAIL = id("input-email");
    private static final By PASSWORD = id("input-password");
    private static final By REPEAT = id("input-repeat-password");
    private static final By ERRORS = AppiumBy.androidPredicateString("text BEGINSWITH 'Please enter'");

    public LoginScreen() {
        visible(id("Login-screen"));
    }

    public LoginScreen signUpForm() {
        tap(id("button-sign-up-container"));
        visible(REPEAT);
        return this;
    }

    public LoginScreen logIn(String email, String password) {
        type(EMAIL, email);
        type(PASSWORD, password);
        tap(id("button-LOGIN"));
        return this;
    }

    public LoginScreen signUp(String email, String password, String repeat) {
        type(EMAIL, email);
        type(PASSWORD, password);
        type(REPEAT, repeat);
        tap(id("button-SIGN UP"));
        return this;
    }

    public LoginScreen typeEmail(String email) {
        type(EMAIL, email);
        return this;
    }

    /** The red lines under the fields, top to bottom, once at least one is there. */
    public List<String> errors() {
        wait.until(d -> present(ERRORS));
        return texts(ERRORS);
    }

    /** What is there right now, without waiting. */
    public List<String> errorsNow() {
        return texts(ERRORS);
    }

    public String passwordShown() {
        return read(PASSWORD);
    }
}
