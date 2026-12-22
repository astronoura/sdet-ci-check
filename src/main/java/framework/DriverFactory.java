package framework;
import org.openqa.selenium.*; import org.openqa.selenium.chrome.*; import org.openqa.selenium.edge.*; import org.openqa.selenium.firefox.*;
public final class DriverFactory { private DriverFactory(){}
  public static WebDriver start(){ boolean h=Boolean.parseBoolean(Config.get("headless")); String b=Config.get("browser"); String[] s=Config.get("window").split("x");
    WebDriver d=switch(b.toLowerCase()){ case "chrome"->{ var o=new ChromeOptions(); if(h) o.addArguments("--headless=new"); yield new ChromeDriver(o); } case "edge"->{ var o=new EdgeOptions(); if(h) o.addArguments("--headless=new"); yield new EdgeDriver(o); } case "firefox"->{ var o=new FirefoxOptions(); if(h) o.addArguments("-headless"); yield new FirefoxDriver(o); } default->throw new IllegalArgumentException("Unknown browser: "+b); };
    d.manage().window().setSize(new Dimension(Integer.parseInt(s[0]),Integer.parseInt(s[1]))); return d; } }
