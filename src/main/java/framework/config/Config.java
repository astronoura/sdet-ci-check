package framework.config;

import java.util.Map;

/** Stand-in for my framework's Config in this small check. */
public final class Config {
    private static final Map<String, String> BASE = Map.of("appium", "http://127.0.0.1:4723", "app", "app.apk", "timeoutSeconds", "10");

    public static String get(String key) {
        return System.getProperty(key, BASE.get(key));
    }

    public static int getInt(String key) {
        return Integer.parseInt(get(key));
    }
}
