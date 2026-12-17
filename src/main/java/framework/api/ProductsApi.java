package framework.api;

import framework.FrameworkException;
import framework.api.model.PageResponse;
import framework.api.model.ProductResponse;
import io.qameta.allure.Step;
import io.restassured.common.mapper.TypeRef;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.math.BigDecimal;

import static io.restassured.RestAssured.given;

public class ProductsApi {
    private final RequestSpecification spec;

    public ProductsApi(RequestSpecification spec) {
        this.spec = spec;
    }

    public Response page(int page) {
        return given(spec).queryParam("page", page).get("/products");
    }

    public Response sorted(String sort, int page) {
        return given(spec).queryParam("sort", sort).queryParam("page", page).get("/products");
    }

    public Response priceBetween(BigDecimal min, BigDecimal max, int page) {
        return given(spec).queryParam("between", "price," + min + "," + max).queryParam("page", page).get("/products");
    }

    @Step("Search products for {query}")
    public Response search(String query) {
        return given(spec).queryParam("q", query).get("/products/search");
    }

    public Response byId(String id) {
        return given(spec).pathParam("id", id).get("/products/{id}");
    }

    public static PageResponse<ProductResponse> asPage(Response response) {
        return response.then().statusCode(200).extract().as(new TypeRef<>() {});
    }

    public ProductResponse findByName(String name) {
        return asPage(search(name)).data().stream()
                .filter(p -> p.name().equals(name))
                .findFirst()
                .orElseThrow(() -> new FrameworkException("No product named \"" + name + "\""));
    }
}
