package pages;
import java.math.BigDecimal; import java.util.List; import org.openqa.selenium.*; import org.openqa.selenium.support.ui.ExpectedConditions;
public class CartPage extends BasePage { private static final By ROOT=By.id("shopping-cart"), ROW=By.cssSelector("#output-cart tbody tr"), NAME=By.cssSelector("td.text-wrap a"), QTY=By.name("quantity"), UPDATE=By.cssSelector("button[formaction*='cart.edit']"), REMOVE=By.cssSelector("a[href*='cart.remove']"), TOTAL=By.cssSelector("#checkout-total tr:last-child td:last-child");
  public CartPage(WebDriver d){ super(d); }
  public CartPage openCart(){ open("checkout/cart"); visible(ROOT); return this; }
  private WebElement row(String n){ return driver.findElements(ROW).stream().filter(r->r.findElement(NAME).getText().trim().equals(n)).findFirst().orElseThrow(()->new NoSuchElementException("No "+n+" in the cart: "+products())); }
  public List<String> products(){ return driver.findElements(ROW).stream().map(r->r.findElement(NAME).getText().trim()).toList(); }
  public int quantity(String n){ return Integer.parseInt(row(n).findElement(QTY).getAttribute("value")); }
  public BigDecimal rowTotal(String n){ return money(row(n).findElement(By.cssSelector("td:last-child")).getText()); }
  public BigDecimal orderTotal(){ return money(text(TOTAL)); }
  public String message(){ return text(ROOT); }
  public CartPage setQuantity(String n,int q){ var r=row(n); var b=r.findElement(QTY); b.clear(); b.sendKeys(String.valueOf(q)); click(r.findElement(UPDATE)); wait.until(ExpectedConditions.stalenessOf(r)); visible(ROOT); return this; }
  public CartPage remove(String n){ var r=row(n); click(r.findElement(REMOVE)); wait.until(ExpectedConditions.stalenessOf(r)); visible(ROOT); return this; } }
