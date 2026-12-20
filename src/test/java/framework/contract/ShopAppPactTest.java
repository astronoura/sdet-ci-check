package framework.contract;

import au.com.dius.pact.consumer.MockServer;
import au.com.dius.pact.consumer.dsl.PactDslWithProvider;
import au.com.dius.pact.consumer.junit5.PactConsumerTestExt;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.PactSpecVersion;
import au.com.dius.pact.core.model.V4Pact;
import au.com.dius.pact.core.model.annotations.Pact;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import shopapp.ShopApp;

import java.math.BigDecimal;
import java.util.Map;

import static au.com.dius.pact.consumer.dsl.LambdaDsl.newJsonBody;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@Tag("contract")
@ExtendWith(PactConsumerTestExt.class)
@PactTestFor(providerName = "MiniShop", pactVersion = PactSpecVersion.V4)
class ShopAppPactTest {
    private static final Map<String, String> JSON = Map.of("Content-Type", "application/json");
    private static final String NO_DELIVERY = "http://127.0.0.1:9";

    @Pact(consumer = "ShopApp")
    V4Pact orderWithCoupon(PactDslWithProvider builder) {
        return builder
                .given("an order with the SAVE10 coupon")
                .uponReceiving("a request for an order with a coupon")
                .pathFromProviderState("/orders/${id}", "/orders/42")
                .method("GET")
                .willRespondWith()
                .status(200)
                .headers(JSON)
                .body(newJsonBody(o -> {
                    o.integerType("id", 42);
                    o.stringType("status", "NEW");
                    o.stringType("coupon", "SAVE10");
                    o.decimalType("total", new BigDecimal("22.50"));
                    o.eachLike("items", item -> item.integerType("quantity", 2));
                }).build())
                .toPact(V4Pact.class);
    }

    @Test
    @PactTestFor(pactMethod = "orderWithCoupon")
    void readsAnOrderWithACoupon(MockServer mockServer) {
        ShopApp.Order order = new ShopApp(mockServer.getUrl(), NO_DELIVERY).order(42, "pact-1");
        assertEquals(42, order.id());
        assertEquals("SAVE10", order.coupon());
        assertEquals(0, new BigDecimal("22.50").compareTo(order.total()));
        assertEquals(2, order.items());
    }

    @Pact(consumer = "ShopApp")
    V4Pact orderWithoutCoupon(PactDslWithProvider builder) {
        return builder
                .given("an order without a coupon")
                .uponReceiving("a request for an order without a coupon")
                .pathFromProviderState("/orders/${id}", "/orders/43")
                .method("GET")
                .willRespondWith()
                .status(200)
                .headers(JSON)
                .body(newJsonBody(o -> {
                    o.integerType("id", 43);
                    o.stringType("status", "NEW");
                    o.nullValue("coupon");
                    o.decimalType("total", new BigDecimal("25.00"));
                    o.eachLike("items", item -> item.integerType("quantity", 2));
                }).build())
                .toPact(V4Pact.class);
    }

    @Test
    @PactTestFor(pactMethod = "orderWithoutCoupon")
    void readsAnOrderWithoutACoupon(MockServer mockServer) {
        ShopApp.Order order = new ShopApp(mockServer.getUrl(), NO_DELIVERY).order(43, "pact-2");
        assertNull(order.coupon());
        assertEquals(2, order.items());
    }

    @Pact(consumer = "ShopApp")
    V4Pact noSuchOrder(PactDslWithProvider builder) {
        return builder
                .uponReceiving("a request for an order that doesn't exist")
                .path("/orders/999999")
                .method("GET")
                .willRespondWith()
                .status(404)
                .headers(JSON)
                .body(newJsonBody(o -> o.stringType("error", "No order 999999")).build())
                .toPact(V4Pact.class);
    }

    @Test
    @PactTestFor(pactMethod = "noSuchOrder")
    void saysWhenThereIsNoSuchOrder(MockServer mockServer) {
        ShopApp app = new ShopApp(mockServer.getUrl(), NO_DELIVERY);
        assertThrows(ShopApp.OrderNotFound.class, () -> app.order(999999, "pact-3"));
    }

    @Pact(consumer = "ShopApp")
    V4Pact placeOrder(PactDslWithProvider builder) {
        return builder
                .given("product 1 is in stock")
                .uponReceiving("a new order for one product")
                .path("/orders")
                .method("POST")
                .headers(JSON)
                .body(newJsonBody(o -> {
                    o.stringType("email", "pact@example.com");
                    o.eachLike("items", item -> {
                        item.integerType("productId", 1);
                        item.integerType("quantity", 2);
                    });
                }).build())
                .willRespondWith()
                .status(201)
                .headers(JSON)
                .body(newJsonBody(o -> o.integerType("id", 7)).build())
                .toPact(V4Pact.class);
    }

    @Test
    @PactTestFor(pactMethod = "placeOrder")
    void placesAnOrder(MockServer mockServer) {
        int id = new ShopApp(mockServer.getUrl(), NO_DELIVERY).placeOrder("pact@example.com", 1, 2, "pact-4");
        assertEquals(7, id);
    }
}
