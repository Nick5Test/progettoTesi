import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.logging.Level;
import java.util.logging.Logger;

public class TC04_RegistrationTest {

    private static final ThreadLocal<WebDriver> driver = new ThreadLocal<>();
    private static final ThreadLocal<WebDriverWait> wait = new ThreadLocal<>();

    public static void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless");
        options.addArguments("--window-size=1920,1080");

        WebDriver webDriver = new ChromeDriver(options);
        driver.set(webDriver);
        wait.set(new WebDriverWait(webDriver, Duration.ofSeconds(10)));
    }

    public static void tearDown() {
        if (driver.get() != null) {
            driver.get().quit();
            driver.remove();
            wait.remove();
        }
    }

    public static String executeRegistration(DataSourceManager.UserData user) {
        Logger.getLogger("org.openqa.selenium").setLevel(Level.SEVERE);
        setUp();
        WebDriver d = driver.get();
        WebDriverWait w = wait.get();
        String status = "PASS";

        try {
            d.get("https://automationexercise.com/login");

            WebElement nameInput = w.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//input[@data-qa='signup-name']")));
            WebElement emailInput = d.findElement(By.xpath("//input[@data-qa='signup-email']"));
            WebElement signupBtn = d.findElement(By.xpath("//button[@data-qa='signup-button']"));
            WebElement acconsentButton = d.findElement(By.xpath("html/body/div/div[2]/div[2]/div[2]/div[2]/button[1]/p"));
            acconsentButton.click();
            nameInput.sendKeys("User " + System.currentTimeMillis()); // Nome random

            if(user.email == null || user.email.isEmpty()){
                throw new IllegalArgumentException("Dato email corrotto o vuoto");
            }
            emailInput.sendKeys(user.email);
            signupBtn.click();

            if (!d.findElements(By.xpath("//p[contains(text(), 'Email Address already exist')]")).isEmpty()) {
                status = "FAILED_USER_EXISTS";
            } else {
                WebElement passInput = w.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//input[@data-qa='password']")));

                if(user.password == null || user.password.isEmpty()){
                    throw new IllegalArgumentException("Dato password corrotto o vuoto!");
                }
                passInput.sendKeys(user.password);

                d.findElement(By.xpath("//button[@data-qa='create-account']")).click();
                w.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//b[text()='Account Created!']")));
            }

        } catch (Exception e) {
            status = "ERROR: " + e.getClass().getSimpleName();
        } finally {
            tearDown();
        }
        return status;
    }
}
