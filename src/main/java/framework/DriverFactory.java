package framework;
import java.net.*; import org.openqa.selenium.*; import org.openqa.selenium.chrome.*; import org.openqa.selenium.edge.*; import org.openqa.selenium.firefox.*; import org.openqa.selenium.remote.RemoteWebDriver;
public final class DriverFactory { private DriverFactory(){}
  static MutableCapabilities options(String browser,boolean headless){ return switch(browser.toLowerCase()){
    case "chrome"->{ var o=new ChromeOptions(); if(headless) o.addArguments("--headless=new"); yield o; }
    case "edge"->{ var o=new EdgeOptions(); if(headless) o.addArguments("--headless=new"); yield o; }
    case "firefox"->{ var o=new FirefoxOptions(); if(headless) o.addArguments("-headless"); yield o; }
    default->throw new IllegalArgumentException("Unknown browser: "+browser); }; }
  /** A local browser, or one on the Grid when gridUrl is set. testName goes to the Grid as se:name. */
  public static WebDriver start(String browser,String testName){ boolean h=Boolean.parseBoolean(Config.get("headless")); var o=options(browser,h); var grid=Config.find("gridUrl"); WebDriver d;
    if(grid.isPresent()){ o.setCapability("se:name",testName); d=new RemoteWebDriver(url(grid.get()),o); }
    else d=switch(o){ case ChromeOptions c->new ChromeDriver(c); case EdgeOptions e->new EdgeDriver(e); case FirefoxOptions f->new FirefoxDriver(f); default->throw new IllegalStateException(); };
    String[] s=Config.get("window").split("x"); d.manage().window().setSize(new Dimension(Integer.parseInt(s[0]),Integer.parseInt(s[1]))); return d; }
  private static URL url(String u){ try{ return URI.create(u).toURL(); }catch(MalformedURLException e){ throw new IllegalArgumentException("Bad gridUrl: "+u,e); } } }
