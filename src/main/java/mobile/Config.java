package mobile;

/** Settings from -D values, with defaults for the pipeline. */
public final class Config {
    private Config() {
    }

    public static String appium() {
        return System.getProperty("appium", "http://127.0.0.1:4723");
    }

    public static String app() {
        return System.getProperty("app", "app.apk");
    }
}
