package tests;
import static org.testng.Assert.*; import java.math.BigDecimal; import java.util.*; import org.testng.annotations.Test; import pages.*;
public class CartTest extends BaseTest { private static final String CLASSIC="iPod Classic", NANO="iPod Nano";
  private BigDecimal add(String n){ var p=new SearchPage(driver()).searchFor(n).openProduct(n); var price=p.price(); p.addToCart(); return price; }
  private static void money(BigDecimal a,BigDecimal e,String m){ assertEquals(a.compareTo(e),0,m+": expected "+e+" but found "+a); }
  @Test(groups="smoke") public void addsOneProduct(){ var price=add(CLASSIC); var c=new CartPage(driver()).openCart(); assertEquals(c.products(),List.of(CLASSIC)); assertEquals(c.quantity(CLASSIC),1); money(c.orderTotal(),price,"order total"); }
  @Test public void addingTwiceMakesTwo(){ var price=add(CLASSIC); new ProductPage(driver()).addToCart(); var c=new CartPage(driver()).openCart(); assertEquals(c.products(),List.of(CLASSIC)); assertEquals(c.quantity(CLASSIC),2); money(c.orderTotal(),price.multiply(BigDecimal.valueOf(2)),"order total"); }
  @Test public void changesTheQuantity(){ var price=add(CLASSIC); var c=new CartPage(driver()).openCart().setQuantity(CLASSIC,3); assertEquals(c.quantity(CLASSIC),3); money(c.orderTotal(),price.multiply(BigDecimal.valueOf(3)),"order total"); }
  @Test public void removesOneOfTwo(){ add(CLASSIC); var left=add(NANO); var c=new CartPage(driver()).openCart(); assertEquals(Set.copyOf(c.products()),Set.of(CLASSIC,NANO)); c.remove(CLASSIC); assertEquals(c.products(),List.of(NANO)); money(c.orderTotal(),left,"order total"); }
  @Test(groups="known-bug") public void rowTotalIsPriceTimesQuantity(){ var price=add(CLASSIC); var c=new CartPage(driver()).openCart().setQuantity(CLASSIC,3); money(c.rowTotal(CLASSIC),price.multiply(BigDecimal.valueOf(3)),"row total"); } }
