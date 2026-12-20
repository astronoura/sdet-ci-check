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
import java.util.TreeSet;

/** Settings: -Dkey first, then config-<env>.properties, then config.properties. */
public final class Config {
    private static final Logger LOG = LoggerFactory.getLogger(Config.class);
    private static final String BASE = "config.properties";
    private static final Properties PROPS = loadOrSayWhy(System.getProperty("env"));

    private Config() {
    }

    private static Properties loadOrSayWhy(String env) {
        try {
            return load(env);
        } catch (FrameworkException e) {
            LOG.error("Settings not loaded: {}", e.getMessage());
            throw e;
        }
    }

    static Properties load(String env) {
        Properties props = read(BASE);
        if (env == null || env.isBlank()) {
            LOG.info("Environment: default, {}", props.getProperty("baseUrl"));
            return props;
        }
        String file = "config-" + env + ".properties";
        Properties overrides = read(file);
        TreeSet<String> unknown = new TreeSet<>(overrides.stringPropertyNames());
        unknown.removeAll(props.stringPropertyNames());
        if (!unknown.isEmpty()) throw new FrameworkException(file + " has settings that " + BASE + " doesn't: " + unknown);
        props.putAll(overrides);
        LOG.info("Environment: {}, {}", env, props.getProperty("baseUrl"));
        return props;
    }

    private static Properties read(String file) {
        InputStream in = Config.class.getClassLoader().getResourceAsStream(file);
        if (in == null) throw new FrameworkException(file + " not found on the classpath");
        try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
            Properties p = new Properties();
            p.load(reader);
            return p;
        } catch (IOException e) {
            throw new FrameworkException("Could not read " + file, e);
        }
    }

    public static String get(String key) {
        String fromCommandLine = System.getProperty(key);
        if (fromCommandLine != null) return fromCommandLine;
        String value = PROPS.getProperty(key);
        if (value == null) throw new FrameworkException("No setting \"" + key + "\" in " + BASE + " or -D" + key);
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
