package framework.api.auth;

import framework.FrameworkException;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static io.restassured.RestAssured.given;

public class TokenProvider {
    private final RequestSpecification spec;
    private final Map<String, String> tokens = new ConcurrentHashMap<>();

    public TokenProvider(RequestSpecification spec) {
        this.spec = spec;
    }

    public String tokenFor(Credentials user) {
        return tokens.computeIfAbsent(user.email(), email -> logIn(user));
    }

    public void forget(Credentials user) {
        tokens.remove(user.email());
    }

    private String logIn(Credentials user) {
        Response response = given(spec)
                .body(Map.of("email", user.email(), "password", user.password()))
                .post("/users/login");
        if (response.statusCode() != 200) {
            throw new FrameworkException("Login failed for " + user.email() + ": " + response.statusCode());
        }
        String token = response.path("access_token");
        if (token == null || token.isBlank()) {
            throw new FrameworkException("Login for " + user.email() + " gave no access_token");
        }
        return token;
    }
}
