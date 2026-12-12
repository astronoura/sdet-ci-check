package framework.driver;

import framework.FrameworkException;

import java.util.Arrays;

public enum Browser {
    CHROME, FIREFOX, EDGE;

    public static Browser from(String name) {
        if (name == null || name.isBlank()) throw new FrameworkException("No browser name given. Use one of " + Arrays.toString(values()));
        for (Browser b : values()) {
            if (b.name().equalsIgnoreCase(name.trim())) return b;
        }
        throw new FrameworkException("Unknown browser \"" + name + "\". Use one of " + Arrays.toString(values()));
    }
}
