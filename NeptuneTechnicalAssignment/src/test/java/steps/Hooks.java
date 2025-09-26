package steps;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import utils.CommonMethods;

public class Hooks {

    @Before
    public void setUp() {
        ChromeOptions opts = new ChromeOptions();
        
        opts.addArguments(
                "--remote-allow-origins=*",
                "--allow-file-access-from-files",
                "--disable-dev-shm-usage",
                "--no-sandbox"
        );
        WebDriver driver = WebDriverManager.chromedriver().capabilities(opts).create();
        CommonMethods.setDriver(driver);
    }

    @After
    public void tearDown(Scenario scenario) {
        WebDriver d = CommonMethods.getDriver();
        if (d != null) {
            try { d.quit(); } catch (Exception ignored) {}
            CommonMethods.setDriver(null);
        }
    }
}
