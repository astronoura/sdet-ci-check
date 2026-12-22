package shop;

import io.restassured.response.Response;
import org.testng.annotations.Test;
import shop.api.Address;
import shop.api.NewUser;
import shop.api.ShopApi;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;
import static shop.db.ShopDb.one;
import static shop.db.ShopDb.rows;

/**
 * Bugs I reported. Each test checks the right behaviour, so it fails today, and TestNG counts that failure
 * as a pass because of expectedExceptions. The day the shop fixes one, its test turns red: time to remove the mark.
 */
@Test(groups = "known-bug")
public class KnownBugTest {
    private final ShopApi api = new ShopApi();
    private final Address address = api.lookup("AT", "1010");

    @Test(expectedExceptions = AssertionError.class, expectedExceptionsMessageRegExp = "(?s)invoice doesn't add up.*")
    public void invoiceAddsUp() {
        String token = api.newCustomer(NewUser.unique("cents"));
        String id = api.order(token, api.cartWith("Drawer Tool Cabinet", 2), address).then().statusCode(201).extract().path("id");
        Map<String, Object> row = one("SELECT subtotal, eco_discount_amount, total FROM invoices WHERE id = ?", id);
        BigDecimal expected = ((BigDecimal) row.get("subtotal")).subtract((BigDecimal) row.get("eco_discount_amount"));
        assertEquals(row.get("total"), expected, "invoice doesn't add up: " + row);
    }

    @Test(expectedExceptions = AssertionError.class, expectedExceptionsMessageRegExp = "(?s)duplicate invoice numbers.*")
    public void invoiceNumbersAreUnique() throws Exception {
        // A race doesn't show every time: five rounds of ten orders, each round started at the same moment.
        List<String> ids = new ArrayList<>();
        for (int round = 1; round <= 5; round++) {
            CountDownLatch go = new CountDownLatch(1);
            List<Callable<String>> orders = new ArrayList<>();
            for (int i = 0; i < 10; i++) {
                String token = api.newCustomer(NewUser.unique("rush" + i));
                String cart = api.cartWith("Hammer", 1);
                orders.add(() -> {
                    go.await();
                    return api.order(token, cart, address).then().statusCode(201).extract().path("id");
                });
            }
            List<String> roundIds = new ArrayList<>();
            try (ExecutorService pool = Executors.newFixedThreadPool(10)) {
                List<Future<String>> futures = orders.stream().map(pool::submit).toList();
                go.countDown();
                for (Future<String> f : futures) {
                    roundIds.add(f.get());
                }
            }
            System.out.println("Round " + round + ": " + duplicates(roundIds).size() + " numbers used twice");
            ids.addAll(roundIds);
        }
        List<Map<String, Object>> twice = duplicates(ids);
        assertTrue(twice.isEmpty(), "duplicate invoice numbers: " + twice);
    }

    private static List<Map<String, Object>> duplicates(List<String> ids) {
        String in = String.join(",", ids.stream().map(x -> "?").toList());
        return rows("SELECT invoice_number, COUNT(*) AS n FROM invoices WHERE id IN (" + in + ")"
                + " GROUP BY invoice_number HAVING COUNT(*) > 1", ids.toArray());
    }

    @Test(expectedExceptions = AssertionError.class, expectedExceptionsMessageRegExp = "(?s)stock didn't go down.*")
    public void orderingLowersTheStock() {
        String token = api.newCustomer(NewUser.unique("stock"));
        long before = ((Number) one("SELECT stock FROM products WHERE name = 'Claw Hammer'").get("stock")).longValue();
        api.order(token, api.cartWith("Claw Hammer", 2), address).then().statusCode(201);
        long after = ((Number) one("SELECT stock FROM products WHERE name = 'Claw Hammer'").get("stock")).longValue();
        assertEquals(after, before - 2, "stock didn't go down after an order of 2");
    }

    @Test(expectedExceptions = AssertionError.class, expectedExceptionsMessageRegExp = "(?s)the same cart was ordered twice.*")
    public void aCartIsOrderedOnce() {
        String token = api.newCustomer(NewUser.unique("again"));
        String cart = api.cartWith("Hammer", 1);
        api.order(token, cart, address).then().statusCode(201);
        Response again = api.order(token, cart, address);
        assertTrue(again.statusCode() >= 400, "the same cart was ordered twice: " + again.statusCode() + " " + again.path("invoice_number"));
    }

    @Test(expectedExceptions = AssertionError.class, expectedExceptionsMessageRegExp = "(?s)an out-of-stock product went into the cart.*")
    public void outOfStockProductStaysOutOfTheCart() {
        long stock = ((Number) one("SELECT stock FROM products WHERE name = 'Long Nose Pliers'").get("stock")).longValue();
        if (stock != 0) {
            throw new IllegalStateException("The test needs Long Nose Pliers out of stock, the database says " + stock);
        }
        Response added = api.add(api.newCart(), api.productId("Long Nose Pliers"), 1);
        assertTrue(added.statusCode() >= 400, "an out-of-stock product went into the cart: " + added.statusCode());
    }
}
