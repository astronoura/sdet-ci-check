package framework.pw.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitForSelectorState;
import framework.data.Product;
import framework.data.SortOption;

import java.math.BigDecimal;
import java.util.List;

public class PwHomePage {
    private final Page page;
    private final Locator cards;

    public PwHomePage(Page page) {
        this.page = page;
        this.cards = page.locator("a[data-test^='product-']");
    }

    public PwHomePage open() {
        page.navigate("/");
        cards.first().waitFor();
        return this;
    }

    public PwHomePage sortBy(SortOption option) {
        return sortBy(option, true);
    }

    public PwHomePage sortBy(SortOption option, boolean waitForSort) {
        page.getByTestId("sort").selectOption(option.value());
        if (waitForSort) {
            page.getByTestId("sorting_completed").waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.ATTACHED));
        }
        return this;
    }

    public List<Product> products() {
        return cards.all().stream().map(card -> new Product(
                card.getByTestId("product-name").innerText().strip(),
                new BigDecimal(card.getByTestId("product-price").innerText().replace("$", "").strip()))).toList();
    }

    public PwProductPage openProduct(String name) {
        page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName(name).setExact(true)).click();
        return new PwProductPage(page);
    }
}
