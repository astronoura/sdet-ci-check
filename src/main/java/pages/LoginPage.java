package pages;
import org.openqa.selenium.*;
public class LoginPage extends BasePage { private static final By EMAIL=By.id("input-email"), PASSWORD=By.id("input-password"), LOGIN=By.cssSelector("#form-login button[type=submit]"), ERROR=By.cssSelector("#alert .alert-danger");
  public LoginPage(WebDriver d){ super(d); }
  public LoginPage openAccount(){ open("account/account"); return this; }
  public boolean isOpen(){ return visible(LOGIN).isDisplayed() && driver.getTitle().equals("Account Login"); } }
