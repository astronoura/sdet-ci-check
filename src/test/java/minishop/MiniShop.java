package minishop;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.InetSocketAddress;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Locale;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

/**
 * MiniShop: a small shop API on a database, for module 8 of the SDET track. It's the system under test, so don't
 * change it: test it from the outside, through its API and its database.
 *
 * MiniShop.start(jdbcUrl, port) creates the tables (src/test/resources/minishop/schema.sql) and starts the API.
 * Port 0 picks a free port; url() gives the address. With -Dminishop.bugs=true it has bugs a developer might leave in.
 *
 * GET  /products            every product: id, name, price, stock
 * POST /orders              {"email": "...", "items": [{"productId": 1, "quantity": 2}], "coupon": "SAVE10"}
 *                           201 {"id", "status": "NEW", "total"}; 400 or 409 {"error"} when it can't
 * GET  /orders/{id}         the order: id, email, status, coupon, total, items
 * POST /orders/{id}/pay     200 {"id", "status": "PAID"}; the receipt email is saved a moment later
 */
public final class MiniShop implements AutoCloseable {
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final BigDecimal SAVE10 = new BigDecimal("0.90");

    private final String jdbcUrl;
    private final boolean bugs = Boolean.getBoolean("minishop.bugs");
    private final HttpServer server;
    private final ScheduledExecutorService mailer = Executors.newSingleThreadScheduledExecutor();

    private MiniShop(String jdbcUrl, int port) throws IOException, SQLException {
        this.jdbcUrl = jdbcUrl;
        try (Connection c = connect(); Statement s = c.createStatement()) {
            s.execute("RUNSCRIPT FROM 'classpath:/minishop/schema.sql'");
        }
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        server.createContext("/", this::handle);
        server.start();
    }

    public static MiniShop start(String jdbcUrl, int port) throws IOException, SQLException {
        return new MiniShop(jdbcUrl, port);
    }

    public String url() {
        return "http://127.0.0.1:" + server.getAddress().getPort();
    }

    @Override
    public void close() {
        server.stop(0);
        mailer.shutdownNow();
    }

    /** Runs the shop on port 8085, with H2's database console on http://localhost:8082 to look at the data. */
    public static void main(String[] args) throws Exception {
        String url = "jdbc:h2:mem:minishop;DB_CLOSE_DELAY=-1";
        MiniShop shop = start(url, 8085);
        org.h2.tools.Server.createWebServer("-webPort", "8082").start();
        System.out.println("MiniShop: " + shop.url() + "/products");
        System.out.println("Database console: http://localhost:8082, JDBC URL " + url + ", user sa, no password");
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(jdbcUrl, "sa", "");
    }

    private record Reply(int status, JsonNode body) {
    }

    private static final class Rejected extends Exception {
        final int status;

        Rejected(int status, String message) {
            super(message);
            this.status = status;
        }
    }

    private void handle(HttpExchange exchange) throws IOException {
        Reply reply;
        try {
            String method = exchange.getRequestMethod();
            String[] path = exchange.getRequestURI().getPath().split("/");
            if (path.length == 2 && path[1].equals("products") && method.equals("GET")) {
                reply = products();
            } else if (path.length == 2 && path[1].equals("orders") && method.equals("POST")) {
                reply = newOrder(JSON.readTree(exchange.getRequestBody()));
            } else if (path.length == 3 && path[1].equals("orders") && method.equals("GET")) {
                reply = order(Integer.parseInt(path[2]));
            } else if (path.length == 4 && path[1].equals("orders") && path[3].equals("pay") && method.equals("POST")) {
                reply = pay(Integer.parseInt(path[2]));
            } else {
                reply = error(404, "No such endpoint: " + method + " " + exchange.getRequestURI().getPath());
            }
        } catch (Rejected e) {
            reply = error(e.status, e.getMessage());
        } catch (JsonProcessingException e) {
            reply = error(400, "The body is not valid JSON");
        } catch (NumberFormatException e) {
            reply = error(404, "No such order");
        } catch (Exception e) {
            reply = error(500, e.toString());
        }
        byte[] bytes = JSON.writeValueAsBytes(reply.body());
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(reply.status(), bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }

    private static Reply error(int status, String message) {
        return new Reply(status, JSON.createObjectNode().put("error", message));
    }

    private Reply products() throws SQLException {
        ArrayNode list = JSON.createArrayNode();
        try (Connection c = connect();
             ResultSet rs = c.createStatement().executeQuery("SELECT id, name, price, stock FROM products ORDER BY id")) {
            while (rs.next()) {
                list.addObject().put("id", rs.getInt("id")).put("name", rs.getString("name"))
                        .put("price", rs.getBigDecimal("price")).put("stock", rs.getInt("stock"));
            }
        }
        return new Reply(200, list);
    }

    private Reply newOrder(JsonNode body) throws SQLException, Rejected {
        String email = body.path("email").asText("").trim();
        JsonNode items = body.path("items");
        String coupon = body.hasNonNull("coupon") ? body.get("coupon").asText() : null;
        if (!email.contains("@")) throw new Rejected(400, "A valid email is required");
        if (!items.isArray() || items.isEmpty()) throw new Rejected(400, "An order needs at least one item");
        if (coupon != null && !coupon.equals("SAVE10")) throw new Rejected(400, "Unknown coupon " + coupon);
        try (Connection c = connect()) {
            c.setAutoCommit(bugs);
            try {
                int customer = customer(c, email);
                int order = insert(c, "INSERT INTO orders (customer_id, status, coupon, total) VALUES (?, 'NEW', ?, 0)",
                        customer, coupon);
                BigDecimal sum = BigDecimal.ZERO;
                for (JsonNode item : items) {
                    int product = item.path("productId").asInt();
                    int quantity = item.path("quantity").asInt();
                    if (quantity < 1 || quantity > 10) throw new Rejected(400, "Quantity must be 1 to 10");
                    String name;
                    BigDecimal price;
                    int stock;
                    try (PreparedStatement ps = c.prepareStatement("SELECT name, price, stock FROM products WHERE id = ?")) {
                        ps.setInt(1, product);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (!rs.next()) throw new Rejected(400, "Unknown product " + product);
                            name = rs.getString("name");
                            price = rs.getBigDecimal("price");
                            stock = rs.getInt("stock");
                        }
                    }
                    if (stock < quantity) throw new Rejected(409, "Only " + stock + " left of " + name);
                    update(c, "UPDATE products SET stock = stock - ? WHERE id = ?", bugs ? 1 : quantity, product);
                    insert(c, "INSERT INTO order_items (order_id, product_id, quantity, unit_price) VALUES (?, ?, ?, ?)",
                            order, product, quantity, price);
                    sum = sum.add(price.multiply(BigDecimal.valueOf(quantity)));
                }
                BigDecimal total = withCoupon(sum, coupon);
                update(c, "UPDATE orders SET total = ? WHERE id = ?", bugs ? sum : total, order);
                if (!bugs) c.commit();
                return new Reply(201, JSON.createObjectNode().put("id", order).put("status", "NEW").put("total", total));
            } catch (Rejected | SQLException e) {
                if (!bugs) c.rollback();
                throw e;
            }
        }
    }

    private int customer(Connection c, String email) throws SQLException {
        String key = bugs ? email : email.toLowerCase(Locale.ROOT);
        try (PreparedStatement ps = c.prepareStatement("SELECT id FROM customers WHERE email = ?")) {
            ps.setString(1, key);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return insert(c, "INSERT INTO customers (email) VALUES (?)", key);
    }

    private static BigDecimal withCoupon(BigDecimal sum, String coupon) {
        return coupon == null ? sum.setScale(2, RoundingMode.HALF_UP) : sum.multiply(SAVE10).setScale(2, RoundingMode.HALF_UP);
    }

    private Reply order(int id) throws SQLException, Rejected {
        try (Connection c = connect()) {
            ObjectNode order = JSON.createObjectNode();
            String coupon;
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT o.id, c.email, o.status, o.coupon FROM orders o JOIN customers c ON c.id = o.customer_id WHERE o.id = ?")) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) throw new Rejected(404, "No order " + id);
                    coupon = rs.getString("coupon");
                    order.put("id", rs.getInt("id")).put("email", rs.getString("email"))
                            .put("status", rs.getString("status")).put("coupon", coupon);
                }
            }
            ArrayNode items = order.putArray("items");
            BigDecimal sum = BigDecimal.ZERO;
            try (PreparedStatement ps = c.prepareStatement("SELECT i.product_id, p.name, i.quantity, i.unit_price "
                    + "FROM order_items i JOIN products p ON p.id = i.product_id WHERE i.order_id = ? ORDER BY i.id")) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        BigDecimal unitPrice = rs.getBigDecimal("unit_price");
                        int quantity = rs.getInt("quantity");
                        items.addObject().put("productId", rs.getInt("product_id")).put("name", rs.getString("name"))
                                .put("quantity", quantity).put("unitPrice", unitPrice);
                        sum = sum.add(unitPrice.multiply(BigDecimal.valueOf(quantity)));
                    }
                }
            }
            order.put("total", withCoupon(sum, coupon));
            return new Reply(200, order);
        }
    }

    private Reply pay(int id) throws SQLException, Rejected {
        String email;
        try (Connection c = connect()) {
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT o.status, c.email FROM orders o JOIN customers c ON c.id = o.customer_id WHERE o.id = ?")) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) throw new Rejected(404, "No order " + id);
                    if (!rs.getString("status").equals("NEW")) throw new Rejected(409, "Order " + id + " is " + rs.getString("status"));
                    email = rs.getString("email");
                }
            }
            update(c, "UPDATE orders SET status = 'PAID' WHERE id = ?", id);
        }
        long delay = ThreadLocalRandom.current().nextLong(200, 601);
        mailer.schedule(() -> {
            try (Connection c = connect()) {
                insert(c, "INSERT INTO emails (order_id, to_address, subject) VALUES (?, ?, ?)", id, email, "Your receipt for order " + id);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }, delay, TimeUnit.MILLISECONDS);
        return new Reply(200, JSON.createObjectNode().put("id", id).put("status", "PAID"));
    }

    private static int insert(Connection c, String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    private static void update(Connection c, String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            ps.executeUpdate();
        }
    }
}
