package framework.mobileui;

import framework.mobile.CartScreen;
import framework.mobile.MobileSort;
import framework.mobile.ProductScreen;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.Comparator;
import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

@Test(groups = "mobile")
public class ShopOnPhoneTest extends MobileBaseTest {
    private static final String BACKPACK = "Sauce Labs Backpack";

    public void sortsByPrice() {
        List<Double> prices = products().sortBy(MobileSort.PRICE_DOWN).prices();
        System.out.println("PRICES " + prices);
        assertTrue(prices.size() >= 2, "prices on the screen");
        assertEquals(prices, prices.stream().sorted(Comparator.reverseOrder()).toList());
    }

    public void addsTwoToTheCart() {
        ProductScreen backpack = products().open(BACKPACK);
        assertEquals(backpack.title(), BACKPACK);
        CartScreen cart = backpack.oneMore().addToCart().openCart();
        System.out.println("CART " + cart.items() + " " + cart.total() + " badge " + cart.header().cartCount());
        assertEquals(cart.total(), 59.98, 0.001);
        assertEquals(cart.header().cartCount(), 2);
    }

    public void keepsTheCartInTheBackground() {
        ProductScreen backpack = products().open(BACKPACK).addToCart();
        driver().runAppInBackground(Duration.ofSeconds(3));
        assertEquals(backpack.header().cartCount(), 1);
    }

    public void findsTheLastProduct() {
        String last = "Test.allTheThings() T-Shirt (yellow)";
        assertTrue(products().scrollToProduct(last).titles().contains(last));
    }

    @Test(groups = {"mobile", "known-bug"})
    public void opensTheSecondProduct() {
        assertEquals(products().open("Sauce Labs Backpack (green)").title(), "Sauce Labs Backpack (green)");
    }
}
