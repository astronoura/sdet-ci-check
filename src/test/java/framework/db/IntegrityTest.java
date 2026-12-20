package framework.db;

import framework.data.TestData;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.testng.Assert.assertEquals;

/** Some normal traffic first, then queries that find broken data: each one should find nothing. */
public class IntegrityTest {
    private final Db db = TheShop.checker();
    private final String email = TestData.uniqueEmail("Traffic");

    @BeforeClass(alwaysRun = true)
    public void traffic() {
        RequestSpecification shop = new RequestSpecBuilder().setBaseUri(TheShop.get().url()).setContentType(ContentType.JSON).build();
        List<Map<String, Object>> bodies = List.of(
                Map.of("email", email, "items", List.of(Map.of("productId", 1, "quantity", 2), Map.of("productId", 2, "quantity", 1)), "coupon", "SAVE10"),
                Map.of("email", email.toLowerCase(), "items", List.of(Map.of("productId", 4, "quantity", 3))),
                Map.of("email", email, "items", List.of(Map.of("productId", 3, "quantity", 1), Map.of("productId", 99, "quantity", 1))));
        for (Map<String, Object> body : bodies) given().spec(shop).body(body).post("/orders");
    }

    @AfterClass(alwaysRun = true)
    public void removeTraffic() {
        Db admin = TheShop.admin();
        String mine = "SELECT o.id FROM orders o JOIN customers c ON c.id = o.customer_id WHERE LOWER(c.email) = LOWER(?)";
        admin.update("DELETE FROM order_items WHERE order_id IN (" + mine + ")", email);
        admin.update("DELETE FROM orders WHERE id IN (" + mine + ")", email);
        admin.update("DELETE FROM customers WHERE LOWER(email) = LOWER(?)", email);
    }

    private void none(String what, String sql) {
        List<Map<String, Object>> rows = db.rows(sql);
        assertEquals(rows, List.of(), what + ": " + rows);
    }

    @Test(groups = "db")
    public void totalsMatchTheirItems() {
        none("orders whose total isn't the sum of their items", """
                SELECT o.id, o.total, SUM(i.quantity * i.unit_price) AS items
                FROM orders o JOIN order_items i ON i.order_id = o.id
                GROUP BY o.id, o.total, o.coupon
                HAVING o.total <> ROUND(SUM(i.quantity * i.unit_price) * CASE WHEN o.coupon = 'SAVE10' THEN 0.9 ELSE 1 END, 2)
                """);
    }

    @Test(groups = "db")
    public void everyOrderHasItems() {
        none("orders with no items", "SELECT o.id FROM orders o LEFT JOIN order_items i ON i.order_id = o.id WHERE i.id IS NULL");
    }

    @Test(groups = "db")
    public void noCustomerTwice() {
        none("emails saved more than once", "SELECT LOWER(email) AS email, COUNT(*) AS n FROM customers GROUP BY LOWER(email) HAVING COUNT(*) > 1");
    }

    @Test(groups = "db")
    public void paidOrdersHaveAReceipt() {
        none("paid orders with no receipt after a minute", """
                SELECT o.id FROM orders o
                WHERE o.status = 'PAID' AND o.created_at < DATEADD(MINUTE, -1, CURRENT_TIMESTAMP)
                AND NOT EXISTS (SELECT 1 FROM emails e WHERE e.order_id = o.id)
                """);
    }
}
