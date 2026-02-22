package dev.christianbaumann;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Migration target: Selenium 3 timeout APIs (deprecated in Selenium 4)
 *
 * Will migrate:
 *   implicitlyWait(10, TimeUnit.SECONDS) → implicitlyWait(Duration.ofSeconds(10))
 *   pageLoadTimeout(30, TimeUnit.SECONDS) → pageLoadTimeout(Duration.ofSeconds(30))
 *   setScriptTimeout(15, TimeUnit.SECONDS) → scriptTimeout(Duration.ofSeconds(15))
 *   new WebDriverWait(driver, 10) → new WebDriverWait(driver, Duration.ofSeconds(10))
 *
 * Run migration:
 *   mvn install -DskipTests && mvn rewrite:dryRun  # preview
 *   mvn install -DskipTests && mvn rewrite:run     # apply
 *   mvn test                                        # verify
 *
 * LST preserves: comments, indentation, formatting, structure
 */
class SeleniumTimeoutTest {

    private WebDriver driver;

    @BeforeAll
    static void setupClass() {
        WebDriverManager.chromedriver().setup();
    }

    @BeforeEach
    void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        driver = new ChromeDriver(options);

        // Selenium 3 timeout API (deprecated)
        driver.manage().timeouts().implicitlyWait(10, TimeUnit.SECONDS);
        driver.manage().timeouts().pageLoadTimeout(30, TimeUnit.SECONDS);
        driver.manage().timeouts().setScriptTimeout(15, TimeUnit.SECONDS);
    }

    @Test
    void pageTitleIsCorrect() {
        driver.get("https://the-internet.herokuapp.com/");
        assertEquals("The Internet", driver.getTitle());
    }

    @Test
    void explicitWaitForElement() {
        driver.get("https://the-internet.herokuapp.com/dynamic_loading/1");

        WebElement startButton = driver.findElement(By.cssSelector("#start button"));
        startButton.click();

        // Selenium 3 WebDriverWait constructor (deprecated)
        WebDriverWait wait = new WebDriverWait(driver, 10);
        WebElement result = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("finish"))
        );

        assertTrue(result.getText().contains("Hello World!"));
    }

    @Test
    void implicitWaitFindsElement() {
        driver.get("https://the-internet.herokuapp.com/tables");
        WebElement table = driver.findElement(By.id("table1"));
        assertTrue(table.isDisplayed());
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
