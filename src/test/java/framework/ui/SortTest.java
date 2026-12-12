package framework.ui;

import framework.checks.ListChecks;
import framework.data.Product;
import framework.data.SortOption;
import framework.pages.HomePage;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class SortTest extends BaseTest {
    @DataProvider
    public Object[][] sortOptions() {
        return Arrays.stream(SortOption.values()).map(o -> new Object[]{o}).toArray(Object[][]::new);
    }

    @Test(groups = "ui", dataProvider = "sortOptions")
    public void sortsTheFirstPage(SortOption option) {
        List<Product> shown = new HomePage(driver()).open().sortBy(option).products();
        assertEquals(shown.size(), 9, "products on the first page");
        assertTrue(option.isSorted(shown), option + " gave " + shown);
        List<String> names = shown.stream().map(Product::name).toList();
        assertEquals(ListChecks.duplicates(names), List.of(), "names shown twice");
    }
}
