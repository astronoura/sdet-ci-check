package framework.contract;

import com.github.tomakehurst.wiremock.http.Fault;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import com.github.tomakehurst.wiremock.stubbing.Scenario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import shopapp.ShopApp;

import java.math.BigDecimal;

import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.serviceUnavailable;
import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("component")
class ShopAppComponentTest {
    @RegisterExtension
    static WireMockExtension miniShop = WireMockExtension.newInstance().options(wireMockConfig().dynamicPort()).failOnUnmatchedRequests(true).build();

    @RegisterExtension
    static WireMockExtension delivery = WireMockExtension.newInstance().options(wireMockConfig().dynamicPort()).failOnUnmatchedRequests(true).build();

    private ShopApp app;

    @BeforeEach
    void anOrderOfThreeItems() {
        app = new ShopApp(miniShop.baseUrl(), delivery.baseUrl());
        miniShop.stubFor(get("/orders/7").willReturn(okJson(
                "{\"id\": 7, \"status\": \"NEW\", \"coupon\": null, \"total\": 25.00,"
                        + " \"items\": [{\"quantity\": 2}, {\"quantity\": 1}]}")));
    }

    @Test
    void addsTheDeliveryPrice() {
        delivery.stubFor(post("/quotes").withRequestBody(equalToJson("{\"city\": \"Cairo\", \"items\": 3}"))
                .willReturn(okJson("{\"fee\": 45.00, \"days\": 2}")));
        ShopApp.Summary summary = app.summary(7, "Cairo", "c-1");
        assertEquals(0, new BigDecimal("45.00").compareTo(summary.deliveryFee()));
        assertEquals(2, summary.days());
    }

    @Test
    void aSlowDeliveryDoesNotHoldThePage() {
        delivery.stubFor(post("/quotes").willReturn(okJson("{\"fee\": 45.00, \"days\": 2}").withFixedDelay(8000)));
        long start = System.nanoTime();
        ShopApp.Summary summary = app.summary(7, "Cairo", "c-2");
        long ms = (System.nanoTime() - start) / 1_000_000;
        System.out.println("slow delivery: " + ms + " ms, " + summary);
        assertTrue(ms < 5000, "took " + ms + " ms");
        assertNull(summary.deliveryFee());
        assertEquals("Delivery price unavailable", summary.note());
    }

    @Test
    void triesOnceMoreAfterA503() {
        delivery.stubFor(post("/quotes").inScenario("busy").whenScenarioStateIs(Scenario.STARTED)
                .willReturn(serviceUnavailable()).willSetStateTo("second try"));
        delivery.stubFor(post("/quotes").inScenario("busy").whenScenarioStateIs("second try")
                .willReturn(okJson("{\"fee\": 45.00, \"days\": 2}")));
        ShopApp.Summary summary = app.summary(7, "Cairo", "c-3");
        assertEquals(0, new BigDecimal("45.00").compareTo(summary.deliveryFee()));
        delivery.verify(2, postRequestedFor(urlEqualTo("/quotes")));
    }

    @Test
    void neverShowsFreeDeliveryWhenDeliveryIsDown() {
        delivery.stubFor(post("/quotes").willReturn(aResponse().withFault(Fault.CONNECTION_RESET_BY_PEER)));
        ShopApp.Summary summary = app.summary(7, "Cairo", "c-4");
        System.out.println("delivery down: " + summary);
        assertNull(summary.deliveryFee());
        assertEquals("Delivery price unavailable", summary.note());
    }

    @Test
    void passesTheCorrelationIdOn() {
        delivery.stubFor(post("/quotes").willReturn(okJson("{\"fee\": 45.00, \"days\": 2}")));
        app.summary(7, "Cairo", "c-5");
        miniShop.verify(getRequestedFor(urlEqualTo("/orders/7")).withHeader("X-Correlation-Id", equalTo("c-5")));
        delivery.verify(postRequestedFor(urlEqualTo("/quotes")).withHeader("X-Correlation-Id", equalTo("c-5")));
    }
}
