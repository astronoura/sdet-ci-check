package framework.db;

import framework.FrameworkException;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class ReadOnlyTest {
    @Test(groups = "db")
    public void theCheckerCannotChangeData() {
        Db checker = TheShop.checker();
        assertFalse(checker.rows("SELECT id FROM products").isEmpty());
        FrameworkException e = expectThrows(FrameworkException.class, () -> checker.update("DELETE FROM emails"));
        System.out.println("checker's delete: " + e.getMessage());
    }
}
