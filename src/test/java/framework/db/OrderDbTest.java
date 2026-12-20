package framework.db;

import framework.data.TestData;
import framework.waits.Retry;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.testng.Assert.*;

public class OrderDbTest {
    private final Db db = TheShop.admin();
    private final ThreadLocal<Integer> product = new ThreadLocal<>();
    private final ThreadLocal<String> email = new ThreadLocal<>();

    private RequestSpecification shop() {
        return new RequestSpecBuilder().setBaseUri(TheShop.get().url()).setContentType(ContentType.JSON).build();
    }

    @BeforeMethod(alwaysRun = true)
    public void productOfMyOwn() {
        String name = "Test Drill " + System.nanoTime();
        db.update("INSERT INTO products (name, price, stock) VALUES (?, ?, ?)", name, new BigDecimal("20.00"), 10);
        product.set((Integer) db.one("SELECT id FROM products WHERE name = ?", name).get("id"));
        email.set(TestData.uniqueEmail("Db.Test"));
    }

    @AfterMethod(alwaysRun = true)
    public void cleanUp() {
        String mine = "SELECT o.id FROM orders o JOIN customers c ON c.id = o.customer_id WHERE LOWER(c.email) = LOWER(?)";
        db.update("DELETE FROM emails WHERE order_id IN (" + mine + ")", email.get());
        db.update("DELETE FROM order_items WHERE order_id IN (" + mine + ") OR product_id = ?", email.get(), product.get());
        db.update("DELETE FROM orders WHERE id IN (" + mine + ")", email.get());
        db.update("DELETE FROM customers WHERE LOWER(email) = LOWER(?)", email.get());
        db.update("DELETE FROM products WHERE id = ?", product.get());
    }

    private int order(int quantity, String coupon) {
        return given().spec(shop())
                .body(Map.of("email", email.get(), "items", List.of(Map.of("productId", product.get(), "quantity", quantity)),
                        "coupon", coupon == null ? "" : coupon))
                .when().post("/orders")
                .then().statusCode(201).extract().path("id");
    }

    @Test(groups = "db")
    public void totalIsSavedWithTheCoupon() {
        int id = given().spec(shop())
                .body(Map.of("email", email.get(), "items", List.of(Map.of("productId", product.get(), "quantity", 3)), "coupon", "SAVE10"))
                .when().post("/orders").then().statusCode(201).extract().path("id");
        Map<String, Object> row = db.one("SELECT status, coupon, total FROM orders WHERE id = ?", id);
        assertEquals(row.get("status"), "NEW");
        assertEquals(row.get("coupon"), "SAVE10");
        assertEquals(row.get("total"), new BigDecimal("54.00"));
    }

    @Test(groups = "db")
    public void stockGoesDownByTheQuantity() {
        given().spec(shop())
                .body(Map.of("email", email.get(), "items", List.of(Map.of("productId", product.get(), "quantity", 4))))
                .when().post("/orders").then().statusCode(201);
        assertEquals(db.one("SELECT stock FROM products WHERE id = ?", product.get()).get("stock"), 6);
    }

    @Test(groups = "db")
    public void oneCustomerWhateverTheCase() {
        for (String typed : List.of(email.get().toUpperCase(), email.get().toLowerCase())) {
            given().spec(shop())
                    .body(Map.of("email", typed, "items", List.of(Map.of("productId", product.get(), "quantity", 1))))
                    .when().post("/orders").then().statusCode(201);
        }
        List<Map<String, Object>> customers = db.rows("SELECT email FROM customers WHERE LOWER(email) = LOWER(?)", email.get());
        assertEquals(customers.size(), 1, "customers: " + customers);
        assertEquals(customers.get(0).get("email"), email.get().toLowerCase());
    }

    @Test(groups = "db")
    public void aRejectedOrderLeavesNothingBehind() {
        given().spec(shop())
                .body(Map.of("email", email.get(), "items", List.of(
                        Map.of("productId", product.get(), "quantity", 2), Map.of("productId", -1, "quantity", 1))))
                .when().post("/orders").then().statusCode(400);
        assertEquals(db.rows("SELECT o.id FROM orders o JOIN customers c ON c.id = o.customer_id WHERE LOWER(c.email) = LOWER(?)", email.get()), List.of());
        assertEquals(db.one("SELECT stock FROM products WHERE id = ?", product.get()).get("stock"), 10);
    }

    @Test(groups = "db")
    public void outOfStockIsRefused() {
        db.update("UPDATE products SET stock = 1 WHERE id = ?", product.get());
        given().spec(shop())
                .body(Map.of("email", email.get(), "items", List.of(Map.of("productId", product.get(), "quantity", 2))))
                .when().post("/orders").then().statusCode(409);
        assertEquals(db.one("SELECT stock FROM products WHERE id = ?", product.get()).get("stock"), 1);
    }

    @Test(groups = "db")
    public void payingSendsOneReceipt() {
        int id = given().spec(shop())
                .body(Map.of("email", email.get(), "items", List.of(Map.of("productId", product.get(), "quantity", 1))))
                .when().post("/orders").then().statusCode(201).extract().path("id");
        given().spec(shop()).when().post("/orders/" + id + "/pay").then().statusCode(200);
        assertEquals(db.one("SELECT status FROM orders WHERE id = ?", id).get("status"), "PAID");
        List<Map<String, Object>> receipts = Retry.withRealSleep().until(
                () -> db.rows("SELECT to_address, subject FROM emails WHERE order_id = ?", id),
                rows -> !rows.isEmpty(), 20, Duration.ofMillis(100));
        assertEquals(receipts.size(), 1);
        assertEquals(receipts.get(0).get("to_address"), email.get().toLowerCase());
    }
}
