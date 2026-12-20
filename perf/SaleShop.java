import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * SaleShop: a small shop on the first minute of a sale, for module 14 of the SDET track. It's the system under test,
 * so don't change it: load it from the outside. It needs Java 17 or later and no libraries: java SaleShop.java
 *
 * GET  /products        every product: id, name, price, stock            one query, 20 ms
 * GET  /products/{id}   one product, or 404                              one query, 10 ms
 * POST /carts           {"productId": 2, "quantity": 1}, 201 {"cartId"}  one query, 10 ms
 * POST /orders          {"cartId": 17}, 201 {"orderId", "total"},        one transaction, 50 ms
 *                       or 409 {"error": "Sold out"}
 * GET  /stats           what a monitoring tool would show. It doesn't use the database.
 *
 * The database is a stand-in: 10 connections, and a query that holds one of them for its time. A request that waits
 * 2 seconds for a connection gives up with 503. Product 1 is the sale item: 100 in stock.
 * With -Dsaleshop.bugs=true it has four performance bugs a developer might leave in.
 */
public final class SaleShop {
    private static final int CONNECTIONS = 10;
    private static final int SALE_STOCK = 100;
    private static final boolean BUGS = Boolean.getBoolean("saleshop.bugs");

    private static final class Product {
        final int id;
        final String name;
        final int cents;
        final AtomicInteger stock;

        Product(int id, String name, int cents, int stock) {
            this.id = id;
            this.name = name;
            this.cents = cents;
            this.stock = new AtomicInteger(stock);
        }

        String json() {
            return String.format(Locale.ROOT, "{\"id\": %d, \"name\": \"%s\", \"price\": %d.%02d, \"stock\": %d}",
                    id, name, cents / 100, cents % 100, stock.get());
        }
    }

    private record Cart(int productId, int quantity) {
    }

    private record Reply(int status, String body) {
    }

    /** No connection came free in 2 seconds. */
    private static final class Busy extends Exception {
    }

    private static final List<Product> PRODUCTS = List.of(
            new Product(1, "Cordless Drill (sale)", 99900, SALE_STOCK), new Product(2, "Claw Hammer", 25000, 1_000_000),
            new Product(3, "Tape Measure", 14500, 1_000_000), new Product(4, "Wood Saw", 36000, 1_000_000),
            new Product(5, "Safety Gloves", 8200, 1_000_000), new Product(6, "Workbench", 299900, 1_000_000),
            new Product(7, "Pliers", 19000, 1_000_000), new Product(8, "Screwdriver Set", 42000, 1_000_000),
            new Product(9, "Spirit Level", 17500, 1_000_000), new Product(10, "Paint Roller", 9900, 1_000_000));

    private static final Semaphore POOL = new Semaphore(CONNECTIONS, true);
    private static final Map<Integer, Cart> CARTS = new ConcurrentHashMap<>();
    private static final AtomicInteger LAST_CART = new AtomicInteger();
    private static final AtomicInteger LAST_ORDER = new AtomicInteger();
    private static final AtomicInteger SALE_SOLD = new AtomicInteger();

    public static void main(String[] args) throws IOException {
        System.setProperty("sun.net.httpserver.nodelay", "true");
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8090;
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 1000);
        server.setExecutor(Executors.newCachedThreadPool());
        server.createContext("/", SaleShop::handle);
        server.start();
        System.out.println("SaleShop: http://127.0.0.1:" + port + "/products" + (BUGS ? " (with bugs)" : ""));
    }

    private static void handle(HttpExchange exchange) throws IOException {
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Reply reply;
        try {
            reply = route(exchange.getRequestMethod(), exchange.getRequestURI().getPath().split("/"), body);
        } catch (Busy e) {
            reply = BUGS ? new Reply(200, "{\"error\": \"The shop is busy, try again\"}")
                    : new Reply(503, "{\"error\": \"The shop is busy, try again\"}");
        } catch (InterruptedException | RuntimeException e) {
            reply = new Reply(500, "{\"error\": \"" + e.getClass().getSimpleName() + "\"}");
        }
        byte[] bytes = reply.body().getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(reply.status(), bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }

    private static Reply route(String method, String[] path, String body) throws Busy, InterruptedException {
        String first = path.length > 1 ? path[1] : "";
        if (method.equals("GET") && first.equals("products") && path.length == 2) return products();
        if (method.equals("GET") && first.equals("products") && path.length == 3) return product(path[2]);
        if (method.equals("POST") && first.equals("carts")) return newCart(body);
        if (method.equals("POST") && first.equals("orders")) return newOrder(body);
        if (method.equals("GET") && first.equals("stats")) return stats();
        return new Reply(404, "{\"error\": \"No such endpoint\"}");
    }

    private static Reply products() throws Busy, InterruptedException {
        connect();
        try {
            query(20);
            StringBuilder list = new StringBuilder("[");
            for (Product p : PRODUCTS) {
                if (BUGS) query(10);
                list.append(list.length() > 1 ? ", " : "").append(p.json());
            }
            return new Reply(200, list.append("]").toString());
        } finally {
            POOL.release();
        }
    }

    private static Reply product(String id) throws Busy, InterruptedException {
        connect();
        try {
            query(10);
            for (Product p : PRODUCTS) {
                if (String.valueOf(p.id).equals(id)) return new Reply(200, p.json());
            }
            return new Reply(404, "{\"error\": \"No such product\"}");
        } finally {
            POOL.release();
        }
    }

    private static Reply newCart(String body) throws Busy, InterruptedException {
        int product = number(body, "productId");
        int quantity = number(body, "quantity");
        if (product < 1 || product > PRODUCTS.size() || quantity < 1 || quantity > 10) {
            return new Reply(400, "{\"error\": \"Unknown product or a bad quantity\"}");
        }
        connect();
        try {
            query(10);
            int id = LAST_CART.incrementAndGet();
            CARTS.put(id, new Cart(product, quantity));
            return new Reply(201, "{\"cartId\": " + id + "}");
        } finally {
            POOL.release();
        }
    }

    private static Reply newOrder(String body) throws Busy, InterruptedException {
        Cart cart = CARTS.remove(number(body, "cartId"));
        if (cart == null) return new Reply(404, "{\"error\": \"No such cart\"}");
        Product product = PRODUCTS.get(cart.productId() - 1);
        connect();
        boolean sold = false;
        try {
            if (BUGS) {
                int left = product.stock.get();
                query(50);
                sold = left >= cart.quantity();
                if (sold) product.stock.addAndGet(-cart.quantity());
            } else {
                sold = product.stock.getAndUpdate(s -> s >= cart.quantity() ? s - cart.quantity() : s) >= cart.quantity();
                query(50);
            }
            if (!sold) return new Reply(409, "{\"error\": \"Sold out\"}");
            if (product.id == 1) SALE_SOLD.addAndGet(cart.quantity());
            int total = product.cents * cart.quantity();
            return new Reply(201, String.format(Locale.ROOT, "{\"orderId\": %d, \"total\": %d.%02d}",
                    LAST_ORDER.incrementAndGet(), total / 100, total % 100));
        } finally {
            if (sold || !BUGS) POOL.release();
        }
    }

    private static Reply stats() {
        return new Reply(200, String.format(Locale.ROOT, "{\"orders\": %d, \"saleItemsSold\": %d, \"saleItemsInStock\": %d, "
                        + "\"freeConnections\": %d, \"waitingForAConnection\": %d, \"openCarts\": %d}",
                LAST_ORDER.get(), SALE_SOLD.get(), PRODUCTS.get(0).stock.get(),
                POOL.availablePermits(), POOL.getQueueLength(), CARTS.size()));
    }

    private static void connect() throws Busy, InterruptedException {
        if (!POOL.tryAcquire(2, TimeUnit.SECONDS)) throw new Busy();
    }

    private static void query(int ms) throws InterruptedException {
        Thread.sleep(ms);
    }

    private static int number(String json, String name) {
        Matcher m = Pattern.compile("\"" + name + "\"\\s*:\\s*(\\d{1,9})").matcher(json);
        return m.find() ? Integer.parseInt(m.group(1)) : 0;
    }
}
