package shop;

import io.restassured.response.Response;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import shop.api.Address;
import shop.api.NewUser;
import shop.api.ShopApi;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.testng.Assert.assertEquals;
import static shop.db.ShopDb.one;
import static shop.db.ShopDb.rows;

@Test(groups = {"api", "db"})
public class OrderApiTest {
    private final ShopApi api = new ShopApi();
    private final Address address = api.lookup("AT", "1010");

    public void orderIsSavedAsSent() {
        String token = api.newCustomer(NewUser.unique("order"));
        String cart = api.cartWith("Combination Pliers", 3, "Wood Saw", 2);
        Response order = api.order(token, cart, address);
        order.then().statusCode(201);
        String id = order.path("id");

        Map<String, Object> invoice = one("SELECT invoice_number, subtotal, total, status, billing_city FROM invoices WHERE id = ?", id);
        assertEquals(invoice.get("invoice_number"), order.path("invoice_number"));
        assertEquals(invoice.get("total"), new BigDecimal("66.81"));
        assertEquals(invoice.get("status"), "AWAITING_FULFILLMENT");
        assertEquals(invoice.get("billing_city"), address.city());

        List<Map<String, Object>> lines = rows("""
                SELECT p.name, l.unit_price, l.quantity, p.price
                FROM invoice_items l JOIN products p ON p.id = l.product_id
                WHERE l.invoice_id = ? ORDER BY p.name""", id);
        assertEquals(lines.size(), 2);
        assertEquals(lines.get(0).get("name"), "Combination Pliers");
        assertEquals(((Number) lines.get(0).get("quantity")).intValue(), 3);
        assertEquals(lines.get(0).get("unit_price"), lines.get(0).get("price"));
        assertEquals(one("SELECT payment_method FROM payments WHERE invoice_id = ?", id).get("payment_method"), "cash-on-delivery");

        Response saved = api.invoice(token, id);
        saved.then().statusCode(200);
        assertEquals(new BigDecimal(saved.path("total").toString()), invoice.get("total"));
        System.out.println("POST answered total=" + order.path("total") + ", GET answered " + saved.path("total") + ", the row says " + invoice.get("total"));
    }

    @DataProvider
    public Object[][] ecoCarts() {
        return new Object[][]{
                {"half eco-friendly", new Object[]{"Wood Saw", 1, "Hammer", 1}, 0},
                {"two of three", new Object[]{"Wood Saw", 2, "Hammer", 1}, 5},
                {"half by quantity", new Object[]{"Wood Saw", 2, "Hammer", 2}, 0},
        };
    }

    @Test(dataProvider = "ecoCarts")
    public void ecoDiscountNeedsMoreThanHalf(String name, Object[] items, int percent) {
        String token = api.newCustomer(NewUser.unique("eco"));
        Response order = api.order(token, api.cartWith(items), address);
        order.then().statusCode(201);
        Map<String, Object> row = one("SELECT eco_discount_percentage FROM invoices WHERE id = ?", (Object) order.path("id"));
        assertEquals(((BigDecimal) row.get("eco_discount_percentage")).intValue(), percent, name);
    }

    public void anotherCustomersInvoiceIsNotFound() {
        String mine = api.newCustomer(NewUser.unique("mine"));
        String other = api.newCustomer(NewUser.unique("other"));
        String id = api.order(mine, api.cartWith("Hammer", 1), address).then().statusCode(201).extract().path("id");
        api.invoice(other, id).then().statusCode(404);
    }
}
