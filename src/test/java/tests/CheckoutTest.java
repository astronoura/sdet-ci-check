package tests;
import static org.testng.Assert.*; import org.testng.annotations.Test; import pages.*;
public class CheckoutTest extends BaseTest {
  private CheckoutPage withOneProduct(){ new SearchPage(driver()).searchFor("iPod Nano").openProduct("iPod Nano").addToCart(); return new CheckoutPage(driver()).openCheckout(); }
  @Test public void emptyCartCannotCheckOut(){ new CheckoutPage(driver()).openCheckout(); assertEquals(driver().getTitle(),"Shopping Cart"); assertTrue(new CartPage(driver()).message().contains("Your shopping cart is empty!")); }
  @Test public void guestNeedsNoPassword(){ var c=withOneProduct(); assertTrue(c.asksForPassword()); assertFalse(c.asGuest().asksForPassword()); }
  @Test public void regionsFollowTheCountry(){ var r=withOneProduct().asGuest().country("Egypt","Al Qahirah").regions(); assertTrue(r.contains("Al Iskandariyah"),r.toString()); } }
