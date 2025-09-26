package steps;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.junit.Assert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import utils.CommonMethods;

import java.util.List;
import java.util.stream.Collectors;

public class BookStoreSteps {

    private WebDriver driver() { return CommonMethods.getDriver(); }


    private WebElement currentBook;

    @Given("User navigates to the Book Store Url")
    public void user_navigates_to_the_book_store_url() {
                CommonMethods.openHtmlFromProject("XPath_Nodes_v1.0.html");

        // Tiny debug to make triage easier if paths move again
        String url = driver().getCurrentUrl();
        System.out.println("[BookStore] URL: " + url);
        System.out.println("[BookStore] PageSource head:\n" +
                driver().getPageSource().substring(0, Math.min(300, driver().getPageSource().length())));
    }

    @When("Book Store page opens")
    public void book_store_page_opens() {
        // <h2>Book store</h2>
        WebElement h2 = driver().findElement(By.tagName("h2"));
        Assert.assertEquals("Book store", h2.getText().trim());
    }

    @Then("Books with titles are displayed")
    public void books_with_titles_are_displayed(DataTable table) {
        List<String> expected = table.asList().stream()
                .map(String::trim).collect(Collectors.toList());

        // <booktitle>Title: Everyday Italian<br></booktitle>
        // Grab *all* titles and strip the "Title:" prefix
        List<String> actual = driver().findElements(By.xpath("//booktitle"))
                .stream()
                .map(e -> e.getText().replaceFirst("(?i)^\\s*Title:\\s*", "").trim())
                .collect(Collectors.toList());

        Assert.assertEquals("Titles list mismatch", expected, actual);
    }

    @When("Book title is {string}")
    public void book_title_is(String expectedTitle) {
        // Find the <book> whose child <booktitle> contains the expected title text
        // and keep that <book> element as the context for the next steps
        String xp = "//book[booktitle[contains(normalize-space(.), '" + escapeForXPath(expectedTitle) + "')]]";
        List<WebElement> matches = driver().findElements(By.xpath(xp));
        Assert.assertFalse("No book found with title: " + expectedTitle, matches.isEmpty());
        currentBook = matches.get(0);

        // Validate the title we found
        String actualTitle = currentBook.findElement(By.tagName("booktitle"))
                .getText().replaceFirst("(?i)^\\s*Title:\\s*", "").trim();
        Assert.assertEquals("Title mismatch", expectedTitle, actualTitle);
    }

    @Then("The author is {string}")
    public void the_author_is(String expectedAuthor) {
        ensureBookSelected();
        String actualAuthor = currentBook.findElement(By.tagName("author"))
                .getText().replaceFirst("(?i)^\\s*-?\\s*author:\\s*", "").trim();
        Assert.assertEquals("Author mismatch", expectedAuthor, actualAuthor);
    }

    @Then("The year is {string}")
    public void the_year_is(String expectedYear) {
        ensureBookSelected();
        String actualYear = currentBook.findElement(By.tagName("year"))
                .getText().replaceFirst("(?i)^\\s*-?\\s*year:\\s*", "").trim();
        Assert.assertEquals("Year mismatch", expectedYear, actualYear);
    }

    @Then("The price is {string}")
    public void the_price_is(String expectedPrice) {
        ensureBookSelected();
        String actualPrice = currentBook.findElement(By.tagName("price"))
                .getText().replaceFirst("(?i)^\\s*-?\\s*price:\\s*", "").trim();
        Assert.assertEquals("Price mismatch", expectedPrice, actualPrice);
    }

    private void ensureBookSelected() {
        if (currentBook == null) {
            throw new IllegalStateException("No book selected. Call step 'Book title is \"...\"' first.");
        }
    }

    // Minimal escaping for quotes in XPath contains()
    private static String escapeForXPath(String s) {
        if (!s.contains("'")) return s;
        // concat('he', "'", 'll', "'", 'o')
        return "concat('" + s.replace("'", "',\"'\",'") + "')";
    }
}
