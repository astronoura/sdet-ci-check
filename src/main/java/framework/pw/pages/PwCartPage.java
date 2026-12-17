package framework.pw.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import java.math.BigDecimal;
import java.util.List;

public class PwCartPage {
    private final Page page;

    PwCartPage(Page page) {
        this.page = page;
        page.getByTestId("proceed-1").waitFor();
    }

    public Locator titles() {
        return page.getByTestId("product-title");
    }

    public List<String> productNames() {
        return titles().allInnerTexts().stream().map(s -> s.replace('\u00A0', ' ').strip()).toList();
    }

    public BigDecimal total() {
        return new BigDecimal(page.getByTestId("cart-total").innerText().replace("$", "").trim());
    }
}
