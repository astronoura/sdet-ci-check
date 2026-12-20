package framework.mobileui;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;

public class WhichProductsTest extends MobileBaseTest {
    @DataProvider
    Object[][] titles() {
        return new Object[][]{{"Sauce Labs Backpack (orange)"}, {"Sauce Labs Backpack (red)"}, {"Sauce Labs Bike Light"}};
    }

    @Test(dataProvider = "titles")
    public void opens(String title) {
        System.out.println("OPENING " + title);
        assertEquals(products().open(title).title(), title);
        System.out.println("OPENED " + title);
    }
}
