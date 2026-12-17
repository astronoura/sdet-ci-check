package framework.pw.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/** The top bar every page shares. */
public class PwHeader {
    private final Page page;

    PwHeader(Page page) {
        this.page = page;
    }

    /** For checks: assertThat(header.cartBadge()).hasText("1") retries. */
    public Locator cartBadge() {
        return page.getByTestId("cart-quantity");
    }

    /** A read: it doesn't wait. 0 when there's no badge yet. */
    public int cartCount() {
        Locator badge = cartBadge();
        return badge.count() == 0 ? 0 : Integer.parseInt(badge.innerText().strip());
    }

    public PwCartPage openCart() {
        page.getByTestId("nav-cart").click();
        return new PwCartPage(page);
    }
}
