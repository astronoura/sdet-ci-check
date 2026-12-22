package shop;

/** Settings: -D values first, then the defaults for my own shop on this computer. */
public final class Config {
    private Config() {}

    public static String get(String key, String fallback) {
        String value = System.getProperty(key);
        return value == null || value.isBlank() ? fallback : value.trim();
    }

    public static String baseUrl() { return get("baseUrl", "http://localhost:4200"); }
    public static String apiUrl() { return get("apiUrl", "http://localhost:8091"); }
    public static String dbUrl() { return get("dbUrl", "jdbc:mariadb://127.0.0.1:3306/toolshop?sslMode=disable"); }
    public static String dbUser() { return get("dbUser", "checker"); }
    public static boolean headless() { return Boolean.parseBoolean(get("headless", "true")); }

    /** The read-only user's password comes from the environment, never from a file in Git. */
    public static String dbPassword() {
        String value = System.getenv("SHOP_DB_PASSWORD");
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Set SHOP_DB_PASSWORD to the read-only user's password");
        }
        return value;
    }
}
