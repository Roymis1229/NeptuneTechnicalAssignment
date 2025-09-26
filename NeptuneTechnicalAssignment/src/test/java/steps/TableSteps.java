package steps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.junit.Assert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import utils.CommonMethods;

public class TableSteps {

    private WebDriver driver() { return CommonMethods.getDriver(); }

    @Given("User navigates to the Table Url")
    public void user_navigates_to_the_table_url() {
        CommonMethods.openHtmlFromProject("WebTable_v1.0.html");
        System.out.println("[Table] URL: " + driver().getCurrentUrl());
        System.out.println("[Table] PageSource head:\n" +
                driver().getPageSource().substring(0, Math.min(400, driver().getPageSource().length())));
    }

    @When("Table page opens")
    public void table_page_opens() {
        WebElement h2 = driver().findElement(By.tagName("h2"));
        Assert.assertTrue(h2.getText().toLowerCase().contains("table"));
    }

    @Then("Country of {string} is {string}")
    public void country_of_is(String company, String expectedCountry) {

        String xp = "//table//tr[td[1][normalize-space()='" + company + "']]/td[3]";
        WebElement cell = driver().findElement(By.xpath(xp));
        String actual = cell.getText().trim();
        Assert.assertEquals("Country mismatch for company: " + company, expectedCountry, actual);
    }
}
