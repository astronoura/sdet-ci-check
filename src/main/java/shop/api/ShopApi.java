package shop.api;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import shop.Config;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;

/** The shop's API, as raw answers: the tests decide what is right. */
public final class ShopApi {
    private final RequestSpecification spec = new RequestSpecBuilder()
            .setBaseUri(Config.apiUrl())
            .setContentType(ContentType.JSON)
            .setAccept(ContentType.JSON)
            .build();

    public Response register(NewUser user) {
        return given(spec).body(Map.of("first_name", user.firstName(), "last_name", user.lastName(),
                "email", user.email(), "password", user.password())).post("/users/register");
    }

    public Response login(String email, String password) {
        return given(spec).body(Map.of("email", email, "password", password)).post("/users/login");
    }

    /** Registers a new customer and returns a token. The token lasts five minutes: get one per test. */
    public String newCustomer(NewUser user) {
        register(user).then().statusCode(201);
        Response login = login(user.email(), user.password());
        login.then().statusCode(200);
        return login.path("access_token");
    }

    public String productId(String name) {
        List<Map<String, Object>> found = given(spec).queryParam("q", name).get("/products/search").path("data");
        return found.stream().filter(p -> name.equals(p.get("name"))).map(p -> (String) p.get("id"))
                .findFirst().orElseThrow(() -> new IllegalArgumentException("No product called " + name));
    }

    public String newCart() {
        return given(spec).post("/carts").then().statusCode(201).extract().path("id");
    }

    public Response add(String cartId, String productId, int quantity) {
        return given(spec).body(Map.of("product_id", productId, "quantity", quantity)).post("/carts/" + cartId);
    }

    /** A cart with these products, by name and quantity: "Wood Saw", 2, "Hammer", 1. */
    public String cartWith(Object... nameAndQuantity) {
        String cart = newCart();
        for (int i = 0; i < nameAndQuantity.length; i += 2) {
            add(cart, productId((String) nameAndQuantity[i]), (Integer) nameAndQuantity[i + 1]).then().statusCode(200);
        }
        return cart;
    }

    /** The shop checks a city against the postcode, so the address comes from its own lookup. */
    public Address lookup(String country, String postcode) {
        Response r = given(spec).queryParam("country", country).queryParam("postcode", postcode).get("/postcode-lookup");
        r.then().statusCode(200);
        return new Address(r.path("street"), r.path("house_number"), r.path("city"), r.path("state"), country, postcode);
    }

    public Response order(String token, String cartId, Address a) {
        return given(spec).auth().oauth2(token).body(Map.of(
                "billing_street", a.street(), "billing_city", a.city(), "billing_state", a.state(),
                "billing_country", a.country(), "billing_postal_code", a.postalCode(),
                "payment_method", "cash-on-delivery", "payment_details", Map.of(), "cart_id", cartId)).post("/invoices");
    }

    public Response invoice(String token, String id) {
        return given(spec).auth().oauth2(token).get("/invoices/" + id);
    }
}
