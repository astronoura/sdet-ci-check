package pages;
import java.math.BigDecimal; import java.util.List; import org.openqa.selenium.*; import org.openqa.selenium.support.ui.*;
public class SearchPage extends BasePage { private static final By CARD=By.cssSelector(".product-thumb"), NAME=By.cssSelector("h4 a"), PRICE=By.cssSelector(".price"), SORT=By.cssSelector("select[id^='input-sort']"), BOX=By.name("search"), RESULT=By.id("product-search");
  public SearchPage(WebDriver d){ super(d); }
  public SearchPage searchFor(String q){ open("common/home"); log.info("search for {}",q); type(BOX,q); driver.findElement(BOX).sendKeys(Keys.ENTER); visible(RESULT); return this; }
  public List<String> names(){ return driver.findElements(CARD).stream().map(c->c.findElement(NAME).getText().trim()).toList(); }
  public List<BigDecimal> prices(){ return driver.findElements(CARD).stream().map(c->money(c.findElement(PRICE).getText())).toList(); }
  public String message(){ return text(RESULT); }
  public SearchPage sortBy(String t){ var old=driver.findElement(CARD); new Select(visible(SORT)).selectByVisibleText(t); wait.until(ExpectedConditions.stalenessOf(old)); visible(RESULT); return this; }
  public ProductPage openProduct(String n){ click(driver.findElements(CARD).stream().map(c->c.findElement(NAME)).filter(a->a.getText().trim().equals(n)).findFirst().orElseThrow(()->new NoSuchElementException("No product called "+n+" in "+names()))); wait.until(ExpectedConditions.titleIs(n)); return new ProductPage(driver); } }
