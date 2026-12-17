package framework.api;

import java.util.Map;

public record CartErrorCase(String name, Map<String, Object> body, String field, String message) {
    @Override
    public String toString() {
        return name;
    }
}
