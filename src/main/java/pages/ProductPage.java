package pages;
import java.math.BigDecimal; import org.openqa.selenium.*; import org.openqa.selenium.support.ui.ExpectedConditions;
public class ProductPage extends BasePage { private static final By ADD=By.id("button-cart"), PRICE=By.cssSelector("h2 .price-new"), MESSAGE=By.cssSelector("#alert .alert-success"), CLOSE=By.cssSelector("#alert .btn-close");
  public ProductPage(WebDriver d){ super(d); }
  public BigDecimal price(){ return money(text(PRICE)); }
  public String addToCart(){ click(ADD); String m=text(MESSAGE); driver.findElement(CLOSE).click(); wait.until(ExpectedConditions.invisibilityOfElementLocated(MESSAGE)); return m; }
  public CartPage openCart(){ return new CartPage(driver).openCart(); } }
