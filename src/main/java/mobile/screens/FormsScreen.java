package mobile.screens;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class FormsScreen extends BaseScreen {
    private static final By INPUT = id("text-input");
    private static final By RESULT = id("input-text-result");
    private static final By SWITCH = id("switch");
    private static final By DROPDOWN = id("Dropdown");
    private static final By CHOSEN = AppiumBy.id("text_input");

    public FormsScreen() {
        visible(id("Forms-screen"));
    }

    public FormsScreen typeText(String value) {
        type(INPUT, value);
        return this;
    }

    public String typed() {
        return read(RESULT);
    }

    public FormsScreen flipSwitch() {
        tap(SWITCH);
        return this;
    }

    public boolean switchOn() {
        return Boolean.parseBoolean(visible(SWITCH).getAttribute("checked"));
    }

    public String switchText() {
        return read(id("switch-text"));
    }

    public FormsScreen choose(String option) {
        tap(DROPDOWN);
        tap(text(option));
        return this;
    }

    public String chosen() {
        return read(CHOSEN);
    }

    public AndroidAlert tapActive() {
        tap(id("button-Active"));
        return new AndroidAlert();
    }

    public FormsScreen tapInactive() {
        tap(id("button-Inactive"));
        return this;
    }
}
