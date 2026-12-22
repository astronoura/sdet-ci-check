package framework;
import java.util.*; import org.openqa.selenium.WebDriver; import org.openqa.selenium.remote.RemoteWebDriver; import org.slf4j.*;
/** One browser per thread. Tests and listeners ask here, never keep their own copy. */
public final class DriverManager { private DriverManager(){}
  private static final Logger log=LoggerFactory.getLogger(DriverManager.class);
  private static final ThreadLocal<WebDriver> DRIVER=new ThreadLocal<>();
  public static WebDriver start(String browser,String testName){ long t0=System.nanoTime(); var d=DriverFactory.start(browser,testName); DRIVER.set(d);
    log.info("{}: {} started in {} ms, session {}",testName,browser,(System.nanoTime()-t0)/1_000_000,((RemoteWebDriver)d).getSessionId()); return d; }
  public static WebDriver get(){ var d=DRIVER.get(); if(d==null) throw new IllegalStateException("No browser on "+Thread.currentThread().getName()); return d; }
  public static Optional<WebDriver> current(){ return Optional.ofNullable(DRIVER.get()); }
  /** Tells the Grid this session failed, so its video is kept. Only on the Grid. */
  public static void markFailed(String testName,Throwable error){ if(Config.find("gridUrl").isEmpty()) return; current().ifPresent(d->{ try{ ((RemoteWebDriver)d).fireSessionEvent("test:failed",Map.of("testName",testName,"error",String.valueOf(error))); }catch(RuntimeException e){ log.warn("Session event not sent: {}",e.getMessage()); } }); }
  public static void quit(){ var d=DRIVER.get(); if(d==null) return; try{ d.quit(); }finally{ DRIVER.remove(); } } }
