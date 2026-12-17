package framework.driver;

import com.sun.net.httpserver.HttpServer;
import framework.config.Config;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.Test;

import java.net.InetSocketAddress;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.testng.Assert.assertTrue;
import static org.testng.Assert.expectThrows;

public class PageLoadLimitTest {
    @Test(groups = "ui")
    public void aPageThatNeverFinishesFailsInTime() throws Exception {
        ExecutorService pool = Executors.newCachedThreadPool();
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.setExecutor(pool);
        server.createContext("/", ex -> {
            byte[] page = "<h1>Shop</h1><img src='/never.png'>".getBytes();
            ex.sendResponseHeaders(200, page.length);
            ex.getResponseBody().write(page);
            ex.close();
        });
        server.createContext("/never.png", ex -> {
            try { Thread.sleep(600_000); } catch (InterruptedException e) { ex.close(); }
        });
        server.start();
        String host = Config.get("grid").isBlank() ? "127.0.0.1" : "host.docker.internal";
        WebDriver driver = DriverFactory.create(Browser.CHROME, true);
        try {
            long start = System.nanoTime();
            TimeoutException e = expectThrows(TimeoutException.class, () -> driver.get("http://" + host + ":" + server.getAddress().getPort() + "/"));
            double seconds = (System.nanoTime() - start) / 1e9;
            System.out.printf("LIMIT %.1f s: %s%n", seconds, e.getMessage().lines().findFirst().orElse(""));
            assertTrue(seconds < 15, "took " + seconds + " s");
        } finally {
            driver.quit();
            server.stop(0);
            pool.shutdownNow();
        }
    }
}
