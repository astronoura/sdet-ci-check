package framework.api;

import framework.api.model.PageResponse;
import framework.api.model.ProductResponse;
import framework.checks.ListChecks;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.*;
import static org.testng.Assert.*;

public class ProductsApiTest {
    private final ProductsApi products = new ProductsApi(ApiSpecs.shop());

    @Test(groups = "api")
    public void firstPageMatchesTheSchema() {
        products.page(1).then().spec(ApiSpecs.json()).statusCode(200)
                .body("current_page", equalTo(1))
                .body("data", not(empty()))
                .body(matchesJsonSchemaInClasspath("schemas/products-page.json"));
    }

    @Test(groups = "api")
    public void aPagePastTheEndIsEmptyAndStillMatches() {
        int last = ProductsApi.asPage(products.page(1)).lastPage();
        products.page(last + 1).then().statusCode(200)
                .body("data", empty())
                .body("from", nullValue())
                .body(matchesJsonSchemaInClasspath("schemas/products-page.json"));
    }

    @Test(groups = "api")
    public void pagesDontShareProducts() {
        List<String> ids = new ArrayList<>();
        ProductsApi.asPage(products.page(1)).data().forEach(p -> ids.add(p.id()));
        ProductsApi.asPage(products.page(2)).data().forEach(p -> ids.add(p.id()));
        assertEquals(ListChecks.duplicates(ids), List.of());
    }

    @Test(groups = "api")
    public void everyPageTogetherHasTheTotal() {
        PageResponse<ProductResponse> first = ProductsApi.asPage(products.page(1));
        List<String> ids = new ArrayList<>();
        for (int page = 1; page <= first.lastPage(); page++) {
            ProductsApi.asPage(products.page(page)).data().forEach(p -> ids.add(p.id()));
        }
        assertEquals(ids.size(), first.total());
        assertEquals(ListChecks.duplicates(ids), List.of());
    }

    @Test(groups = "api")
    public void sortByPriceAscending() {
        List<BigDecimal> prices = ProductsApi.asPage(products.sorted("price,asc", 1)).data().stream()
                .map(ProductResponse::price).toList();
        assertTrue(ListChecks.isSorted(prices, Comparator.naturalOrder()), "Not sorted: " + prices);
    }

    @Test(groups = "api")
    public void sortByPriceDescending() {
        List<BigDecimal> prices = ProductsApi.asPage(products.sorted("price,desc", 1)).data().stream()
                .map(ProductResponse::price).toList();
        assertTrue(ListChecks.isSorted(prices, Comparator.reverseOrder()), "Not sorted: " + prices);
    }

    @Test(groups = "api")
    public void priceRange() {
        BigDecimal min = new BigDecimal("10");
        BigDecimal max = new BigDecimal("30");
        List<BigDecimal> prices = ProductsApi.asPage(products.priceBetween(min, max, 1)).data().stream()
                .map(ProductResponse::price).toList();
        assertFalse(prices.isEmpty());
        for (BigDecimal price : prices) {
            assertTrue(price.compareTo(min) >= 0 && price.compareTo(max) <= 0, "Out of range: " + price);
        }
    }

    @Test(groups = "api")
    public void searchFindsWordsThatStartWithTheQuery() {
        products.search("hamm").then().statusCode(200)
                .body("data.name", everyItem(containsStringIgnoringCase("hamm")))
                .body("data.name", hasItem("Claw Hammer"))
                .body("data.name", not(hasItem("Sledgehammer")));
        products.search("ammer").then().statusCode(200).body("total", equalTo(0));
    }

    @Test(groups = "api")
    public void unknownProductIs404() {
        products.byId("01NOPE").then().spec(ApiSpecs.json()).statusCode(404)
                .body("message", equalTo("Requested item not found"));
    }

    @Test(groups = "api")
    public void oneProductById() {
        ProductResponse pliers = products.findByName("Combination Pliers");
        ProductResponse again = products.byId(pliers.id()).then().statusCode(200).extract().as(ProductResponse.class);
        assertEquals(again, pliers);
    }

    @Test(groups = "api")
    public void sortByNameAscending() {
        List<String> names = ProductsApi.asPage(products.sorted("name,asc", 1)).data().stream()
                .map(ProductResponse::name).toList();
        assertTrue(ListChecks.isSorted(names, Comparator.naturalOrder()), "Not sorted: " + names);
    }

    @Test(groups = "api")
    public void sortByNameDescending() {
        List<String> names = ProductsApi.asPage(products.sorted("name,desc", 1)).data().stream()
                .map(ProductResponse::name).toList();
        assertTrue(ListChecks.isSorted(names, Comparator.reverseOrder()), "Not sorted: " + names);
    }

    /** The shop's page doesn't send GET: it sends QUERY (RFC 10008), with the options in the body. */
    @Test(groups = "api")
    public void sortsTheWayThePageAsks() {
        List<BigDecimal> prices = ProductsApi.asPage(
                        given(ApiSpecs.shop()).body(Map.of("page", "1", "sort", "price,asc")).when().request("QUERY", "/products"))
                .data().stream().map(ProductResponse::price).toList();
        assertTrue(ListChecks.isSorted(prices, Comparator.naturalOrder()), "Not sorted: " + prices);
    }
}
