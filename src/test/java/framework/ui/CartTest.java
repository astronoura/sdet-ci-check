package framework.ui;

import framework.checks.ListChecks;
import framework.pages.CartPage;
import framework.pages.HomePage;
import framework.pages.ProductPage;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class CartTest extends BaseTest {
    @Test(groups = "ui")
    public void addingAProductFillsTheCart() {
        ProductPage product = new HomePage(driver()).open().openProduct("Combination Pliers");
        BigDecimal price = product.price();
        product.addToCart();
        assertEquals(product.header().cartCount(), 1);

        CartPage cart = product.header().openCart();
        assertEquals(cart.productNames(), List.of("Combination Pliers"));
        assertEquals(cart.total(), price);
    }

    @Test(groups = "ui")
    public void twoProductsInAnyOrder() {
        List<String> added = List.of("Bolt Cutters", "Combination Pliers");
        ProductPage product = null;
        for (String name : added) {
            product = new HomePage(driver()).open().openProduct(name).addToCart();
        }
        List<String> shown = product.header().openCart().productNames();
        assertTrue(ListChecks.sameItems(added, shown),
                "missing " + ListChecks.missing(added, shown) + ", extra " + ListChecks.missing(shown, added));
    }
}
