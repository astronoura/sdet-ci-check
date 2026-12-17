package framework.api;

import framework.api.model.CartItem;
import framework.api.model.CartResponse;
import framework.data.TestData;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.*;
import static org.testng.Assert.*;

public class CartsApiTest {
    private final CartsApi carts = new CartsApi(ApiSpecs.shop());
    private String pliers;
    private final ThreadLocal<String> cartOfThisTest = new ThreadLocal<>();

    @BeforeClass(alwaysRun = true)
    public void findProduct() {
        pliers = new ProductsApi(ApiSpecs.shop()).findByName("Combination Pliers").id();
    }

    @BeforeMethod(alwaysRun = true)
    public void newCart() {
        cartOfThisTest.set(carts.newCart());
    }

    private String cart() {
        return cartOfThisTest.get();
    }

    @AfterMethod(alwaysRun = true)
    public void deleteCart() {
        String cart = cartOfThisTest.get();
        cartOfThisTest.remove();
        if (cart != null) {
            carts.delete(cart).then().statusCode(anyOf(is(204), is(404)));
        }
    }

    @Test(groups = "api")
    public void addThenRead() {
        carts.add(cart(), pliers, 2).then().statusCode(200).body("result", equalTo("item added or updated"));
        carts.get(cart()).then().statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/cart.json"))
                .body("cart_items", hasSize(1))
                .body("cart_items[0].quantity", equalTo(2))
                .body("cart_items[0].product.name", equalTo("Combination Pliers"));
    }

    @Test(groups = "api")
    public void addingAgainAddsUp() {
        carts.add(cart(), pliers, 2).then().statusCode(200);
        carts.add(cart(), pliers, 3).then().statusCode(200);
        CartResponse read = carts.read(cart());
        assertEquals(read.items().stream().map(CartItem::quantity).toList(), List.of(5));
    }

    @Test(groups = "api")
    public void putSetsTheQuantity() {
        carts.add(cart(), pliers, 2).then().statusCode(200);
        carts.setQuantity(cart(), pliers, 7).then().statusCode(200);
        assertEquals(carts.read(cart()).items().get(0).quantity(), 7);
    }

    @Test(groups = "api")
    public void removeEmptiesTheCart() {
        carts.add(cart(), pliers, 1).then().statusCode(200);
        carts.remove(cart(), pliers).then().statusCode(204);
        carts.get(cart()).then().statusCode(200).body("cart_items", empty());
    }

    @Test(groups = "api")
    public void deletedCartIsGone() {
        carts.delete(cart()).then().statusCode(204);
        carts.get(cart()).then().statusCode(404);
        carts.delete(cart()).then().statusCode(404).body("message", equalTo("Cart doesnt exists"));
    }

    @Test(groups = "api")
    public void boundariesOneAndNinetyNine() {
        carts.add(cart(), pliers, 1).then().statusCode(200);
        carts.setQuantity(cart(), pliers, 99).then().statusCode(200);
        assertEquals(carts.read(cart()).items().get(0).quantity(), 99);
    }

    @Test(groups = "api")
    public void ninetyNineThenOneMore() {
        carts.add(cart(), pliers, 99).then().statusCode(200);
        carts.add(cart(), pliers, 1);
        System.out.println("### 99 + 1 gives " + carts.read(cart()).items().get(0).quantity());
    }

    @DataProvider
    public Iterator<Object[]> badItems() {
        return TestData.listOf("testdata/cart-errors.json", CartErrorCase.class).stream()
                .map(c -> new Object[]{c})
                .iterator();
    }

    @Test(groups = "api", dataProvider = "badItems")
    public void badItemIs422(CartErrorCase c) {
        Map<String, Object> body = new HashMap<>(c.body());
        body.replaceAll((key, value) -> "{pliers}".equals(value) ? pliers : value);
        carts.add(cart(), body).then().spec(ApiSpecs.json()).statusCode(422)
                .body("errors." + c.field(), hasItem(c.message()));
        carts.get(cart()).then().body("cart_items", empty());
    }
}
