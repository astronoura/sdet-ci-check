package framework.config;

import framework.FrameworkException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

public final class Config {
    private static final Logger LOG = LoggerFactory.getLogger(Config.class);
    private static final String FILE = "config.properties";
    private static final Properties PROPS = load();

    private Config() {
    }

    private static Properties load() {
        InputStream in = Config.class.getClassLoader().getResourceAsStream(FILE);
        if (in == null) throw new FrameworkException(FILE + " not found on the classpath");
        try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
            Properties p = new Properties();
            p.load(reader);
            LOG.info("Loaded {} settings from {}", p.size(), FILE);
            return p;
        } catch (IOException e) {
            throw new FrameworkException("Could not read " + FILE, e);
        }
    }

    public static String get(String key) {
        String fromCommandLine = System.getProperty(key);
        if (fromCommandLine != null) return fromCommandLine;
        String value = PROPS.getProperty(key);
        if (value == null) throw new FrameworkException("No setting \"" + key + "\" in " + FILE + " or -D" + key);
        return value.trim();
    }

    public static int getInt(String key) {
        String value = get(key);
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new FrameworkException("Setting \"" + key + "\" should be a whole number, not \"" + value + "\"", e);
        }
    }

    public static boolean getBoolean(String key) {
        String value = get(key);
        if (value.equalsIgnoreCase("true")) return true;
        if (value.equalsIgnoreCase("false")) return false;
        throw new FrameworkException("Setting \"" + key + "\" should be true or false, not \"" + value + "\"");
    }
}
