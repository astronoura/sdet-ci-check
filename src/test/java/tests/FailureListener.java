package tests;
import java.nio.file.*; import org.openqa.selenium.*; import org.slf4j.*; import org.testng.*;
public class FailureListener implements ITestListener { private static final Logger log=LoggerFactory.getLogger(FailureListener.class);
  @Override public void onTestFailure(ITestResult r){ if(!(r.getInstance() instanceof BaseTest t)||t.driver()==null) return; try{ var f=Path.of("target","screenshots",r.getTestClass().getRealClass().getSimpleName()+"."+r.getName()+".png"); Files.createDirectories(f.getParent()); Files.write(f,((TakesScreenshot)t.driver()).getScreenshotAs(OutputType.BYTES)); log.info("{} failed at {}, screenshot {}",r.getName(),t.driver().getCurrentUrl(),f); }catch(Exception e){ log.warn("No screenshot: {}",e.getMessage()); } } }
