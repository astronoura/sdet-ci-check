package tests;
import framework.DriverManager; import io.qameta.allure.*; import java.nio.file.*; import org.openqa.selenium.*; import org.slf4j.*; import org.testng.*;
public class FailureListener implements ITestListener { private static final Logger log=LoggerFactory.getLogger(FailureListener.class);
  @Override public void onTestFailure(ITestResult r){ String name=r.getTestClass().getRealClass().getSimpleName()+"."+r.getName(); var d=DriverManager.current(); if(d.isEmpty()) return;
    try{ String browser=((HasCapabilities)d.get()).getCapabilities().getBrowserName(); var f=Path.of("target","screenshots",name+"-"+browser+".png"); Files.createDirectories(f.getParent()); byte[] png=((TakesScreenshot)d.get()).getScreenshotAs(OutputType.BYTES); Files.write(f,png); Allure.attachment("Screenshot","image/png",new java.io.ByteArrayInputStream(png),AttachmentOptions.withFileExtension("png")); log.info("{} failed at {}, screenshot {}",name,d.get().getCurrentUrl(),f); }catch(Exception e){ log.warn("No screenshot: {}",e.getMessage()); }
    DriverManager.markFailed(name,r.getThrowable()); } }
