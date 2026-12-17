package framework;

import framework.data.Address;
import framework.data.Customer;
import framework.data.Product;
import framework.data.SortOption;
import framework.driver.Browser;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.testng.Assert.*;

public class PatternsUnitTest {
    @Test(groups = "unit")
    public void browserNamesIgnoreCaseAndSpaces() {
        assertEquals(Browser.from("chrome"), Browser.CHROME);
        assertEquals(Browser.from(" Firefox "), Browser.FIREFOX);
        assertEquals(Browser.from("EDGE"), Browser.EDGE);
    }

    @Test(groups = "unit")
    public void unknownBrowserNamesTheChoices() {
        FrameworkException e = expectThrows(FrameworkException.class, () -> Browser.from("safari"));
        assertEquals(e.getMessage(), "Unknown browser \"safari\". Use one of [CHROME, FIREFOX, EDGE]");
    }

    @Test(groups = "unit")
    public void valueOfIsCaseSensitive() {
        IllegalArgumentException e = expectThrows(IllegalArgumentException.class, () -> Browser.valueOf("chrome"));
        assertEquals(e.getMessage(), "No enum constant framework.driver.Browser.chrome");
    }

    @Test(groups = "unit")
    public void eachCustomerGetsItsOwnEmail() {
        assertNotEquals(Customer.builder().build().email(), Customer.builder().build().email());
    }

    @Test(groups = "unit")
    public void builderChangesOnlyWhatYouSet() {
        Customer c = Customer.builder().lastName("").address(Address.builder().city("Giza").build()).build();
        assertEquals(c.firstName(), "Mona");
        assertEquals(c.lastName(), "");
        assertEquals(c.address().city(), "Giza");
        assertEquals(c.address().country(), "EG");
    }

    @Test(groups = "unit")
    public void sortRulesAllowTies() {
        Product a = new Product("Hammer", new BigDecimal("12.58"));
        Product b = new Product("Pliers", new BigDecimal("12.58"));
        Product c = new Product("Washers", new BigDecimal("3.55"));
        assertTrue(SortOption.PRICE_HIGH_TO_LOW.isSorted(List.of(a, b, c)));
        assertTrue(SortOption.PRICE_HIGH_TO_LOW.isSorted(List.of(b, a, c)));
        assertFalse(SortOption.PRICE_LOW_TO_HIGH.isSorted(List.of(a, c)));
        assertTrue(SortOption.NAME_Z_TO_A.isSorted(List.of(c, b, a)));
    }

    @Test(groups = "unit")
    public void bigDecimalEqualsLooksAtTheScale() {
        assertNotEquals(new BigDecimal("12.0"), new BigDecimal("12.00"));
        assertEquals(new BigDecimal("12.0").compareTo(new BigDecimal("12.00")), 0);
    }
}
