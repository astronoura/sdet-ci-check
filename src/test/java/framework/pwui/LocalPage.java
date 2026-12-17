package framework.pwui;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

/** A small page served by the test itself: CI runners can't reach the public shop. */
final class LocalPage implements AutoCloseable {
    private static final String HTML = """
            <!doctype html>
            <title>Local shop</title>
            <style>
              #toast { position: fixed; top: 0; left: 0; width: 300px; height: 80px; background: #2e7d32; color: #fff; }
            </style>
            <a href="#cart" data-test="nav-cart">Cart</a>
            <button data-test="save" disabled>Save</button>
            <p data-test="status">Loading</p>
            <script>
              setTimeout(() => {
                document.querySelector('[data-test=save]').disabled = false;
                document.querySelector('[data-test=status]').textContent = 'Ready';
              }, 1500);
              document.querySelector('[data-test=save]').addEventListener('click', () => {
                const toast = document.createElement('div');
                toast.id = 'toast';
                toast.textContent = 'Saved';
                document.body.append(toast);
                setTimeout(() => toast.remove(), 2000);
                setTimeout(() => document.querySelector('[data-test=status]').textContent = 'Saved at\\u00A0' + new Date().getHours() + 'h', 800);
              });
              addEventListener('hashchange', () => document.querySelector('[data-test=status]').textContent = 'Cart open');
            </script>
            """;

    private final HttpServer server;

    LocalPage() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", ex -> {
            byte[] body = HTML.getBytes(StandardCharsets.UTF_8);
            ex.getResponseHeaders().add("Content-Type", "text/html; charset=utf-8");
            ex.sendResponseHeaders(200, body.length);
            ex.getResponseBody().write(body);
            ex.close();
        });
        server.start();
    }

    String url() {
        return "http://127.0.0.1:" + server.getAddress().getPort() + "/";
    }

    @Override
    public void close() {
        server.stop(0);
    }
}
