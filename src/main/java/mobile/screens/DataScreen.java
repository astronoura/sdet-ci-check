package mobile.screens;

/** Four places to keep a value: memory, AsyncStorage, SQLite and SecureStore. */
public class DataScreen extends BaseScreen {
    public static final String[] TIERS = {"memory", "async", "sqlite", "secure"};

    public DataScreen() {
        visible(id("DataManagement-screen"));
    }

    public DataScreen save(String tier, String value) {
        type(scrollId("data-" + tier + "-input"), value);
        closeKeyboard();
        tap(scrollId("button-data-" + tier + "-save"));
        return this;
    }

    public String stored(String tier) {
        return scrollTo("data-" + tier + "-readout").getText();
    }

    private org.openqa.selenium.By scrollId(String accessibilityId) {
        scrollTo(accessibilityId);
        return id(accessibilityId);
    }
}
