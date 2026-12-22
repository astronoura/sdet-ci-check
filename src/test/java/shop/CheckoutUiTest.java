package shop;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import shop.api.NewUser;
import shop.api.ShopApi;
import shop.driver.DriverManager;
import shop.pages.CheckoutPage;
import shop.pages.ProductPage;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNull;
import static shop.db.ShopDb.one;

@Listeners(ScreenshotOnFailure.class)
@Test(groups = "ui")
public class CheckoutUiTest {
    private final ShopApi api = new ShopApi();
    private WebDriver driver() { return DriverManager.driver(); }

    @BeforeMethod(alwaysRun = true)
    public void start() { DriverManager.start(); }

    @AfterMethod(alwaysRun = true)
    public void stop() { DriverManager.quit(); }

    public void orderPlacedOnThePageIsSaved() {
        NewUser user = NewUser.unique("page");
        String token = api.newCustomer(user);
        String cart = api.cartWith("Combination Pliers", 3, "Wood Saw", 2);

        CheckoutPage checkout = new CheckoutPage(driver()).openAs(token, cart);
        assertEquals(checkout.productNames(), List.of("Combination Pliers", "Wood Saw"));
        BigDecimal pageTotal = checkout.total();
        String number = checkout.placeOrder("AT", "1010", "5");

        Map<String, Object> invoice = one("""
                SELECT i.total, i.billing_city, u.email, (SELECT COUNT(*) FROM invoice_items l WHERE l.invoice_id = i.id) AS line_count
                FROM invoices i JOIN users u ON u.id = i.user_id WHERE i.invoice_number = ?""", number);
        assertEquals(invoice.get("total"), pageTotal, "the page's total against the saved invoice");
        assertEquals(invoice.get("email"), user.email());
        assertEquals(((Number) invoice.get("line_count")).intValue(), 2);
        assertNull(checkout.sessionCartId(), "the page still remembers the ordered cart");
    }

    @Test(groups = "known-bug", expectedExceptions = AssertionError.class,
            expectedExceptionsMessageRegExp = "(?s)the page's total against the saved invoice.*")
    public void ecoTotalOnThePageMatchesTheInvoice() {
        String token = api.newCustomer(NewUser.unique("page-eco"));
        String cart = api.cartWith("Drawer Tool Cabinet", 2);
        CheckoutPage checkout = new CheckoutPage(driver()).openAs(token, cart);
        BigDecimal subtotal = checkout.subtotal(), eco = checkout.ecoDiscount(), pageTotal = checkout.total();
        String number = checkout.placeOrder("AT", "1010", "5");
        Map<String, Object> row = one("SELECT subtotal, eco_discount_amount, total FROM invoices WHERE invoice_number = ?", number);
        System.out.println("The page: " + subtotal + " - " + eco + " = " + pageTotal + "; the row: " + row);
        assertEquals(row.get("total"), pageTotal, "the page's total against the saved invoice");
    }

    @Test(groups = "db")
    public void outOfStockProductCantBeAdded() {
        Map<String, Object> product = one("SELECT id, stock FROM products WHERE name = 'Long Nose Pliers'");
        assertEquals(((Number) product.get("stock")).intValue(), 0, "the test needs a product with no stock");
        ProductPage page = new ProductPage(driver()).open((String) product.get("id"));
        assertFalse(page.canAddToCart(), "Add to cart is enabled for a product the database says is sold out");
        assertEquals(page.stockMessage(), "Out of stock");
    }
}
