package framework.api;

import framework.api.model.CartResponse;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class CartsApi {
    private final RequestSpecification spec;

    public CartsApi(RequestSpecification spec) {
        this.spec = spec;
    }

    public Response create() {
        return given(spec).post("/carts");
    }

    public String newCart() {
        return create().then().statusCode(201).extract().path("id");
    }

    public Response add(String cartId, String productId, int quantity) {
        return add(cartId, Map.of("product_id", productId, "quantity", quantity));
    }

    public Response add(String cartId, Map<String, ?> body) {
        return given(spec).pathParam("cartId", cartId).body(body).post("/carts/{cartId}");
    }

    public Response setQuantity(String cartId, String productId, int quantity) {
        return given(spec).pathParam("cartId", cartId)
                .body(Map.of("product_id", productId, "quantity", quantity))
                .put("/carts/{cartId}/product/quantity");
    }

    public Response remove(String cartId, String productId) {
        return given(spec).pathParam("cartId", cartId).pathParam("productId", productId)
                .delete("/carts/{cartId}/product/{productId}");
    }

    public Response get(String cartId) {
        return given(spec).pathParam("cartId", cartId).get("/carts/{cartId}");
    }

    public CartResponse read(String cartId) {
        return get(cartId).then().statusCode(200).extract().as(CartResponse.class);
    }

    public Response delete(String cartId) {
        return given(spec).pathParam("cartId", cartId).delete("/carts/{cartId}");
    }
}
