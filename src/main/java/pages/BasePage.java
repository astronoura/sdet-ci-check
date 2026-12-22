package pages;
import framework.Config; import java.math.BigDecimal; import java.time.Duration; import org.openqa.selenium.*; import org.openqa.selenium.support.ui.*; import org.slf4j.*;
public abstract class BasePage { protected final Logger log=LoggerFactory.getLogger(getClass()); protected final WebDriver driver; protected final WebDriverWait wait;
  protected BasePage(WebDriver d){ driver=d; wait=new WebDriverWait(d,Duration.ofSeconds(Long.parseLong(Config.get("timeoutSeconds")))); }
  protected void open(String route){ driver.get(Config.get("baseUrl")+"index.php?route="+route); }
  protected WebElement visible(By by){ return wait.until(ExpectedConditions.visibilityOfElementLocated(by)); }
  protected void click(By by){ log.info("click {}",by); click(wait.until(ExpectedConditions.elementToBeClickable(by))); }
  protected void click(WebElement e){ ((JavascriptExecutor)driver).executeScript("arguments[0].scrollIntoView({block: 'center', behavior: 'instant'})", e); wait.until(ExpectedConditions.elementToBeClickable(e)).click(); }
  protected void type(By by,String t){ var e=visible(by); e.clear(); e.sendKeys(t); }
  protected String text(By by){ return visible(by).getText().trim(); }
  protected static BigDecimal money(String s){ return new BigDecimal(s.replaceAll("[$,]","").trim()); } }
