package framework.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** A component: one part of the home page, with its own locators. */
public class SearchBar extends BasePage {
    private static final By QUERY = testId("search-query");
    private static final By SUBMIT = testId("search-submit");
    private static final By DONE = testId("search_completed");

    public SearchBar(WebDriver driver) {
        super(driver);
    }

    public HomePage searchFor(String text) {
        type(QUERY, text);
        click(SUBMIT);
        wait.until(ExpectedConditions.presenceOfElementLocated(DONE));
        return new HomePage(driver);
    }
}
