package framework.report;


import org.junit.jupiter.api.Tag;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.junit.jupiter.api.Assertions.*;

@Tag("unit")
class WebhookSenderTest {
    private HttpServer server;
    private final List<String> bodies = new CopyOnWriteArrayList<>();
    private final List<String> types = new CopyOnWriteArrayList<>();
    private volatile int status = 200;

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/hook", exchange -> {
            types.add(exchange.getRequestMethod() + " " + exchange.getRequestHeaders().getFirst("Content-Type"));
            bodies.add(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            byte[] answer = "ok".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(status, answer.length);
            exchange.getResponseBody().write(answer);
            exchange.close();
        });
        server.start();
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    private URI hook() {
        return URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/hook");
    }

    @Test
    void postsTheTextAsJson() throws IOException {
        new WebhookSender(hook()).send("FAILED smoke\n- \"quoted\" test");

        assertEquals(List.of("POST application/json"), types);
        assertEquals(List.of("{\"text\":\"FAILED smoke\\n- \\\"quoted\\\" test\"}"), bodies);
    }

    @Test
    void anErrorStatusThrows() {
        status = 500;
        IOException e = assertThrows(IOException.class, () -> new WebhookSender(hook()).send("hi"));
        assertEquals("The webhook answered 500: ok", e.getMessage());
    }

    @Test
    void noServerThrows() {
        URI gone = hook();
        server.stop(0);
        IOException e = assertThrows(IOException.class, () -> new WebhookSender(gone).send("hi"));
        System.out.println("no server: " + e);
    }
}
