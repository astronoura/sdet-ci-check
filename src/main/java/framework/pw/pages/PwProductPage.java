package framework.pw.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import java.math.BigDecimal;
import java.util.regex.Pattern;

public class PwProductPage {
    private final Page page;
    private final Locator add;

    PwProductPage(Page page) {
        this.page = page;
        this.add = page.getByTestId("add-to-cart");
        add.waitFor();
    }

    public BigDecimal price() {
        return new BigDecimal(page.getByTestId("unit-price").innerText().strip());
    }

    /** Waits until the badge shows one more: leaving the page before that loses the product. */
    public PwProductPage addToCart() {
        int before = header().cartCount();
        add.click();
        header().cartBadge()
                .filter(new Locator.FilterOptions().setHasText(Pattern.compile("^\\s*" + (before + 1) + "\\s*$")))
                .waitFor();
        return this;
    }

    public PwHeader header() {
        return new PwHeader(page);
    }
}
