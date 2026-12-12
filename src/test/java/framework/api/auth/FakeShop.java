package framework.api.auth;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

class FakeShop implements AutoCloseable {
    static final String EMAIL = "tester@example.com";
    static final String PASSWORD = "not-a-real-password";

    private final HttpServer server;
    final AtomicInteger logins = new AtomicInteger();
    final List<String> authHeaders = new CopyOnWriteArrayList<>();
    volatile String token = UUID.randomUUID().toString();

    FakeShop() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/users/login", this::login);
        server.createContext("/users/me", ex -> {
            String auth = ex.getRequestHeaders().getFirst("Authorization");
            authHeaders.add(String.valueOf(auth));
            if (("Bearer " + token).equals(auth)) answer(ex, 200, "{\"email\":\"" + EMAIL + "\"}");
            else answer(ex, 401, "{\"message\":\"Unauthorized\"}");
        });
        server.createContext("/users", ex -> {
            String auth = ex.getRequestHeaders().getFirst("Authorization");
            if (("Bearer " + token).equals(auth)) answer(ex, 403, "{\"message\":\"Forbidden\"}");
            else answer(ex, 401, "{\"message\":\"Unauthorized\"}");
        });
        server.start();
    }

    private void login(HttpExchange ex) throws IOException {
        logins.incrementAndGet();
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        if (body.contains("\"" + EMAIL + "\"") && body.contains("\"" + PASSWORD + "\"")) {
            answer(ex, 200, "{\"access_token\":\"" + token + "\",\"token_type\":\"bearer\",\"expires_in\":300}");
        } else {
            answer(ex, 401, "{\"error\":\"Unauthorized\"}");
        }
    }

    private static void answer(HttpExchange ex, int status, String json) throws IOException {
        byte[] b = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", "application/json");
        ex.sendResponseHeaders(status, b.length);
        ex.getResponseBody().write(b);
        ex.close();
    }

    String url() {
        return "http://127.0.0.1:" + server.getAddress().getPort();
    }

    @Override
    public void close() {
        server.stop(0);
    }
}
