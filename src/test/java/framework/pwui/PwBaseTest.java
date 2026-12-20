package framework.pwui;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.Tracing;
import framework.pw.PwSession;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;

import java.nio.file.Path;

public abstract class PwBaseTest {
    private final ThreadLocal<Page> page = new ThreadLocal<>();

    @BeforeMethod(alwaysRun = true)
    public void newPage() {
        Page p = PwSession.newPage();
        p.context().tracing().start(new Tracing.StartOptions().setScreenshots(true).setSnapshots(true).setSources(false));
        page.set(p);
    }

    @AfterMethod(alwaysRun = true)
    public void closePage(ITestResult result) {
        Page p = page.get();
        if (p == null) return;
        Tracing.StopOptions stop = new Tracing.StopOptions();
        if (!result.isSuccess()) {
            Path file = Path.of("target", "traces", result.getMethod().getMethodName() + ".zip");
            stop.setPath(file);
            System.out.println("TRACE " + file);
        }
        p.context().tracing().stop(stop);
        p.context().close();
        page.remove();
    }

    @AfterSuite(alwaysRun = true)
    public void closePlaywright() {
        PwSession.closeAll();
    }

    protected Page page() {
        return page.get();
    }
}
