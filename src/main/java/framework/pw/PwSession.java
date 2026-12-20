package framework.pw;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import framework.config.Config;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** One Playwright and one browser per thread: Playwright for Java isn't thread-safe. A new context per test. */
public final class PwSession {
    private record PerThread(Playwright playwright, Browser browser) {
    }

    private static final ThreadLocal<PerThread> THREAD = new ThreadLocal<>();
    private static final List<PerThread> ALL = new CopyOnWriteArrayList<>();

    private PwSession() {
    }

    private static PerThread forThisThread() {
        PerThread pt = THREAD.get();
        if (pt == null) {
            long t = System.nanoTime();
            Playwright playwright = Playwright.create();
            playwright.selectors().setTestIdAttribute("data-test");
            Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions()
                    .setHeadless(Config.getBoolean("headless")));
            System.out.printf("PW started on %s in %.1f s%n", Thread.currentThread().getName(), (System.nanoTime() - t) / 1e9);
            pt = new PerThread(playwright, browser);
            THREAD.set(pt);
            ALL.add(pt);
        }
        return pt;
    }

    /** A fresh context (cookies, storage) and page for one test. */
    public static Page newPage() {
        BrowserContext context = forThisThread().browser().newContext(new Browser.NewContextOptions()
                .setBaseURL(Config.get("baseUrl"))
                .setViewportSize(1280, 800));
        context.setDefaultTimeout(Config.getInt("timeoutSeconds") * 1000.0);
        return context.newPage();
    }

    /** Close every thread's Playwright once all tests are done. */
    public static void closeAll() {
        for (PerThread pt : ALL) pt.playwright().close();
        ALL.clear();
    }
}
