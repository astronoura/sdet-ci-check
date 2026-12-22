package shop;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;

import static org.testng.Assert.assertEquals;
import static shop.db.ShopDb.rows;

/** Rules every row must follow, checked after the other tests. Each query should find nothing. */
@Test(groups = "integrity")
public class IntegrityTest {

    @DataProvider
    public Object[][] rules() {
        return new Object[][]{
                {"an invoice without lines", "SELECT invoice_number FROM invoices i WHERE NOT EXISTS (SELECT 1 FROM invoice_items l WHERE l.invoice_id = i.id)"},
                {"an invoice without one payment", "SELECT invoice_number FROM invoices i WHERE (SELECT COUNT(*) FROM payments p WHERE p.invoice_id = i.id) <> 1"},
                {"a line with no quantity", "SELECT id FROM invoice_items WHERE quantity < 1"},
                {"a customer's invoice without a customer", "SELECT invoice_number FROM invoices i WHERE i.user_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM users u WHERE u.id = i.user_id)"},
                {"a total below zero", "SELECT invoice_number FROM invoices WHERE total < 0"},
        };
    }

    @Test(dataProvider = "rules")
    public void findsNothing(String rule, String sql) {
        List<Map<String, Object>> found = rows(sql);
        assertEquals(found, List.of(), rule + ": " + found.size() + " rows");
    }
}
