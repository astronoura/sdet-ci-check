package framework.pwui;

import framework.checks.ListChecks;
import framework.pw.pages.PwCartPage;
import framework.pw.pages.PwHomePage;
import framework.pw.pages.PwProductPage;
import framework.ui.InStock;
import framework.ui.TestRandom;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class PwCartTest extends PwBaseTest {
    @Test(groups = "pw")
    public void addingAProductFillsTheCart() {
        String name = InStock.firstPage(1).get(0);
        PwProductPage product = new PwHomePage(page()).open().openProduct(name);
        BigDecimal price = product.price();
        product.addToCart();
        assertThat(product.header().cartBadge()).hasText("1");

        PwCartPage cart = product.header().openCart();
        assertEquals(cart.productNames(), List.of(name));
        assertEquals(cart.total(), price);
    }

    @Test(groups = "pw")
    public void twoProductsInAnyOrder() {
        List<String> inStock = new ArrayList<>(InStock.firstPage(5));
        Collections.shuffle(inStock, TestRandom.forTest("twoProductsInAnyOrder"));
        List<String> added = inStock.subList(0, 2);
        PwProductPage product = null;
        for (String name : added) {
            product = new PwHomePage(page()).open().openProduct(name).addToCart();
        }
        List<String> shown = product.header().openCart().productNames();
        assertTrue(ListChecks.sameItems(added, shown),
                "missing " + ListChecks.missing(added, shown) + ", extra " + ListChecks.missing(shown, added));
    }
}
