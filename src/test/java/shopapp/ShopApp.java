package shopapp;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;

/**
 * ShopApp: a small service that uses two others, for module 13 of the SDET track. It's a system under test, so don't
 * change it: test it from the outside.
 *
 * It calls MiniShop (module 8) for orders and a Delivery service for prices:
 *
 * GET  {miniShop}/orders/{id}   reads the order's id, status, coupon, total and each item's quantity
 * POST {miniShop}/orders        places an order for one product and reads the new order's id
 * POST {delivery}/quotes        {"city": "Cairo", "items": 3} gives {"fee": 45.00, "days": 2}
 *
 * Every request carries the caller's X-Correlation-Id header. Delivery gets 2 seconds to answer and one more try after
 * a 5xx answer or a dropped connection; when it can't answer, the summary says so and has no fee.
 * With -Dshopapp.bugs=true it has bugs a developer might leave in.
 */
public final class ShopApp {

    /** An order as ShopApp reads it from MiniShop. coupon is null when the order has none. */
    public record Order(int id, String status, String coupon, BigDecimal total, int items) {
    }

    /** What the checkout page shows. deliveryFee and days are null when Delivery couldn't give a price. */
    public record Summary(int orderId, String status, String coupon, BigDecimal total, int items,
                          BigDecimal deliveryFee, Integer days, String note) {
    }

    /** MiniShop has no such order. */
    public static final class OrderNotFound extends RuntimeException {
        OrderNotFound(int id) {
            super("No order " + id);
        }
    }

    /** MiniShop said no: the status and MiniShop's own message. */
    public static final class Rejected extends RuntimeException {
        public final int status;

        Rejected(int status, String message) {
            super(status + ": " + message);
            this.status = status;
        }
    }

    private static final ObjectMapper JSON = new ObjectMapper()
            .enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS);
    private static final Duration DELIVERY_TIMEOUT = Duration.ofSeconds(2);

    private final URI miniShop;
    private final URI delivery;
    private final boolean bugs = Boolean.getBoolean("shopapp.bugs");
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();

    /** For example new ShopApp("http://127.0.0.1:8085", "http://127.0.0.1:8090"). */
    public ShopApp(String miniShopUrl, String deliveryUrl) {
        this.miniShop = URI.create(miniShopUrl);
        this.delivery = URI.create(deliveryUrl);
    }

    /** The order from MiniShop, with a delivery price from Delivery when it can give one. */
    public Summary summary(int orderId, String city, String correlationId) {
        Order order = order(orderId, correlationId);
        JsonNode quote = quote(city, order.items(), correlationId);
        if (quote == null && bugs) {
            return new Summary(order.id(), order.status(), order.coupon(), order.total(), order.items(),
                    new BigDecimal("0.00"), null, "Free delivery");
        }
        if (quote == null) {
            return new Summary(order.id(), order.status(), order.coupon(), order.total(), order.items(),
                    null, null, "Delivery price unavailable");
        }
        return new Summary(order.id(), order.status(), order.coupon(), order.total(), order.items(),
                quote.path("fee").decimalValue(), quote.path("days").asInt(), null);
    }

    /** One order from MiniShop. */
    public Order order(int orderId, String correlationId) {
        HttpResponse<String> response = send(HttpRequest.newBuilder(miniShop.resolve("/orders/" + orderId))
                .header("X-Correlation-Id", correlationId).GET());
        if (response.statusCode() == 404) throw new OrderNotFound(orderId);
        if (response.statusCode() != 200) throw new Rejected(response.statusCode(), read(response).path("error").asText());
        JsonNode order = read(response);
        int items = 0;
        for (JsonNode item : order.path("items")) items += item.path("quantity").asInt();
        String coupon = order.path("coupon").isTextual() ? order.path("coupon").asText() : null;
        return new Order(order.path("id").asInt(), order.path("status").asText(), coupon,
                order.path("total").decimalValue(), items);
    }

    /** Places an order for one product and returns MiniShop's id for it. */
    public int placeOrder(String email, int productId, int quantity, String correlationId) {
        ObjectNode body = JSON.createObjectNode().put("email", email);
        body.putArray("items").addObject().put("productId", productId).put("quantity", quantity);
        HttpResponse<String> response = send(HttpRequest.newBuilder(miniShop.resolve("/orders"))
                .header("Content-Type", "application/json").header("X-Correlation-Id", correlationId)
                .POST(HttpRequest.BodyPublishers.ofString(body.toString())));
        if (response.statusCode() != 201) throw new Rejected(response.statusCode(), read(response).path("error").asText());
        return read(response).path("id").asInt();
    }

    /** Delivery's quote, or null when it can't give one in time. */
    private JsonNode quote(String city, int items, String correlationId) {
        String body = JSON.createObjectNode().put("city", city).put("items", items).toString();
        HttpRequest.Builder request = HttpRequest.newBuilder(delivery.resolve("/quotes"))
                .header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(body));
        if (!bugs) request.timeout(DELIVERY_TIMEOUT).header("X-Correlation-Id", correlationId);
        for (int attempt = 1; attempt <= 2; attempt++) {
            try {
                HttpResponse<String> response = http.send(request.build(), HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() == 200) return JSON.readTree(response.body());
                if (response.statusCode() < 500) return null;
            } catch (HttpTimeoutException e) {
                return null;
            } catch (IOException e) {
                // a dropped connection: try once more
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return null;
            }
        }
        return null;
    }

    private HttpResponse<String> send(HttpRequest.Builder request) {
        try {
            return http.send(request.build(), HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new IllegalStateException("MiniShop didn't answer: " + e, e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted", e);
        }
    }

    private static JsonNode read(HttpResponse<String> response) {
        try {
            return JSON.readTree(response.body());
        } catch (IOException e) {
            throw new IllegalStateException("Not JSON: " + response.body(), e);
        }
    }
}
