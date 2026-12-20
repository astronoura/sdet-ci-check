package framework.pwui;

import framework.checks.ListChecks;
import framework.data.Product;
import framework.data.SortOption;
import framework.pw.pages.PwHomePage;
import org.testng.annotations.Test;

import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class PwSortTest extends PwBaseTest {
    @Test(groups = "pw")
    public void sortsTheFirstPage() {
        SortOption option = SortOption.PRICE_HIGH_TO_LOW;
        List<Product> shown = new PwHomePage(page()).open().sortBy(option).products();
        assertEquals(shown.size(), 9, "products on the first page");
        assertTrue(option.isSorted(shown), option + " gave " + shown);
        assertEquals(ListChecks.duplicates(shown.stream().map(Product::name).toList()), List.of(), "names shown twice");
    }
}
