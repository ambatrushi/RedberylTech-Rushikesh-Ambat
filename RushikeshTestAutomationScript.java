import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.*;

public class RushikeshTestAutomationScript {

    WebDriver driver;
    WebDriverWait wait;
    String baseUrl = "https://example.com/create-ticket";

    @BeforeEach
    void setUp() {
        // I assumed that the user session is already authenticated
        driver = new ChromeDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        driver.get(baseUrl);
    }

    @AfterEach
    void tearDown() {
        driver.quit();
    }

    By getLocator(String id) {
        return By.cssSelector("[data-testid='" + id + "']");
    }

    void fillForm(String title, String email) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(getLocator("title"))).sendKeys(title);
        driver.findElement(getLocator("email")).sendKeys(email);

        Select priority = new Select(driver.findElement(getLocator("priority")));
        priority.selectByValue("high");

        driver.findElement(getLocator("submit-ticket")).click();
    }

    @Test
    void validTitleCreatesTicket() {
        fillForm("Login", "test@example.com");
        String message = wait.until(ExpectedConditions.visibilityOfElementLocated(getLocator("success-message")))
                .getText();
        assertTrue(message.matches("Ticket created: TKT-\\d{5}"));
    }

    @Test
    void shortTitleShowsError() {
        fillForm("Logi", "test@example.com");
        String error = wait.until(ExpectedConditions.visibilityOfElementLocated(getLocator("title-error"))).getText();
        assertEquals("Title must be 5-80 characters.", error);
        assertTrue(wait.until(ExpectedConditions.invisibilityOfElementLocated(getLocator("success-message"))));
    }
}
