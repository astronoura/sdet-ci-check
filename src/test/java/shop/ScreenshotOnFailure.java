package shop;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.ITestResult;
import shop.driver.DriverManager;

import java.nio.file.Files;
import java.nio.file.Path;

/** Saves what the browser showed when a page test failed: a screenshot, the address and the page's text. */
public class ScreenshotOnFailure implements ITestListener {
    @Override
    public void onTestFailure(ITestResult result) {
        try {
            WebDriver driver = DriverManager.driver();
            Path folder = Files.createDirectories(Path.of("target", "screenshots"));
            String name = result.getTestClass().getRealClass().getSimpleName() + "." + result.getMethod().getMethodName();
            Files.write(folder.resolve(name + ".png"), ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES));
            Files.writeString(folder.resolve(name + ".txt"), driver.getCurrentUrl() + "\n\n"
                    + driver.findElement(org.openqa.selenium.By.tagName("body")).getText());
        } catch (Exception e) {
            System.err.println("No screenshot: " + e);
        }
    }
}
