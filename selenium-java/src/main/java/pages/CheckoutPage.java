package pages;
import java.util.List; import org.openqa.selenium.*; import org.openqa.selenium.support.ui.*;
public class CheckoutPage extends BasePage { private static final By GUEST=By.id("input-guest"), PASSWORD=By.id("input-password"), COUNTRY=By.id("input-shipping-country"), ZONE=By.id("input-shipping-zone");
  public CheckoutPage(WebDriver d){ super(d); }
  public CheckoutPage openCheckout(){ open("checkout/checkout"); return this; }
  public String title(){ return driver.getTitle(); }
  public CheckoutPage asGuest(){ click(GUEST); wait.until(ExpectedConditions.invisibilityOfElementLocated(PASSWORD)); return this; }
  public boolean asksForPassword(){ return driver.findElement(PASSWORD).isDisplayed(); }
  public CheckoutPage country(String c,String region){ new Select(visible(COUNTRY)).selectByVisibleText(c); wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//select[@id='input-shipping-zone']/option[normalize-space()='"+region+"']"))); return this; }
  public List<String> regions(){ return new Select(driver.findElement(ZONE)).getOptions().stream().map(WebElement::getText).toList(); } }
