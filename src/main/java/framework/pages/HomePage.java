package framework.pages;

import framework.config.Config;
import framework.data.Product;
import framework.data.SortOption;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import java.math.BigDecimal;
import java.util.List;

public class HomePage extends BasePage {
    private static final By SORT = testId("sort");
    private static final By SORT_DONE = testId("sorting_completed");
    private static final By CARDS = By.cssSelector("a[data-test^='product-']");
    private static final By NAME = testId("product-name");
    private static final By PRICE = testId("product-price");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    @Step("Open the home page")
    public HomePage open() {
        driver.get(Config.get("baseUrl"));
        visible(CARDS);
        return this;
    }

    public HomePage sortBy(SortOption option) {
        new Select(visible(SORT)).selectByValue(option.value());
        wait.until(ExpectedConditions.presenceOfElementLocated(SORT_DONE));
        return this;
    }

    public List<Product> products() {
        return driver.findElements(CARDS).stream().map(HomePage::toProduct).toList();
    }

    @Step("Open the product {name}")
    public ProductPage openProduct(String name) {
        click(By.xpath("//h5[@data-test='product-name' and normalize-space()='" + name + "']"));
        return new ProductPage(driver);
    }

    private static Product toProduct(WebElement card) {
        String name = card.findElement(NAME).getText().trim();
        String price = card.findElement(PRICE).getText().replace("$", "").trim();
        return new Product(name, new BigDecimal(price));
    }
}
