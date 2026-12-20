package framework.contract;

import au.com.dius.pact.provider.junit5.HttpTestTarget;
import au.com.dius.pact.provider.junit5.PactVerificationContext;
import au.com.dius.pact.provider.junit5.PactVerificationInvocationContextProvider;
import au.com.dius.pact.provider.junitsupport.Provider;
import au.com.dius.pact.provider.junitsupport.State;
import au.com.dius.pact.provider.junitsupport.loader.PactBroker;
import au.com.dius.pact.provider.junitsupport.loader.PactBrokerConsumerVersionSelectors;
import au.com.dius.pact.provider.junitsupport.loader.SelectorBuilder;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import minishop.MiniShop;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestTemplate;
import org.junit.jupiter.api.extension.ExtendWith;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;

@Tag("provider-broker")
@Provider("MiniShop")
@PactBroker(url = "http://127.0.0.1:9292", enablePendingPacts = "true", providerBranch = "main")
class MiniShopBrokerPactTest {
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final HttpClient HTTP = HttpClient.newHttpClient();
    private static MiniShop shop;

    @BeforeAll
    static void startShop() throws Exception {
        shop = MiniShop.start("jdbc:h2:mem:pactbroker;DB_CLOSE_DELAY=-1", 0);
    }

    @AfterAll
    static void stopShop() {
        shop.close();
    }

    @BeforeEach
    void pointAtTheShop(PactVerificationContext context) {
        URI url = URI.create(shop.url());
        context.setTarget(new HttpTestTarget(url.getHost(), url.getPort()));
    }

    @PactBrokerConsumerVersionSelectors
    public static SelectorBuilder selectors() {
        return new SelectorBuilder().mainBranch().deployedOrReleased();
    }

    @TestTemplate
    @ExtendWith(PactVerificationInvocationContextProvider.class)
    void verify(PactVerificationContext context) {
        context.verifyInteraction();
    }

    @State("an order with the SAVE10 coupon")
    Map<String, Object> orderWithCoupon() throws Exception {
        return Map.of("id", newOrder("SAVE10"));
    }

    @State("an order without a coupon")
    Map<String, Object> orderWithoutCoupon() throws Exception {
        return Map.of("id", newOrder(null));
    }

    @State("product 1 is in stock")
    void productOneInStock() {
        // MiniShop starts with 20 of product 1: nothing to set up.
    }

    private static int newOrder(String coupon) throws Exception {
        ObjectNode body = JSON.createObjectNode().put("email", "state@example.com").put("coupon", coupon);
        body.putArray("items").addObject().put("productId", 2).put("quantity", 1);
        HttpResponse<String> response = HTTP.send(HttpRequest.newBuilder(URI.create(shop.url() + "/orders"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString())).build(), HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 201) throw new IllegalStateException("Setup failed: " + response.body());
        return JSON.readTree(response.body()).path("id").asInt();
    }
}
