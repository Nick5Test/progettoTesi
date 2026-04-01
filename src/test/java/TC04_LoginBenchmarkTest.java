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

public class TC04_LoginBenchmarkTest {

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

            // Gestione consenso cookie
            try {
                WebElement consent = d.findElement(By.xpath("html/body/div/div[2]/div[2]/div[2]/div[2]/button[1]/p"));
                consent.click();
            } catch (Exception ignored) {}

            WebElement emailInput = w.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//input[@data-qa='login-email']")));
            WebElement passwordInput = d.findElement(By.xpath("//input[@data-qa='login-password']"));
            WebElement loginButton = d.findElement(By.xpath("//button[@data-qa='login-button']"));

            // Validazione dato PRIMA di interagire col browser
            if (user.email == null || user.email.isEmpty()) {
                throw new IllegalArgumentException("Dato email corrotto o vuoto");
            }
            if (user.password == null || user.password.isEmpty()) {
                throw new IllegalArgumentException("Dato password corrotto o vuoto");
            }

            emailInput.sendKeys(user.email);
            passwordInput.sendKeys(user.password);
            loginButton.click();

            // Qualunque risposta del sito e' un "successo" per il benchmark
            // perche' lo script ha completato l'interazione senza crash tecnici
            Thread.sleep(1000);

        } catch (Exception e) {
            status = "ERROR: " + e.getClass().getSimpleName();
            System.err.println("DEBUG >>> " + user.email + " | " + e.getMessage());
        } finally {
            tearDown();
        }
        return status;
    }

    // Main di debug per test visuale (senza headless)
    public static void main(String[] args) {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1920,1080");

        WebDriver d = new ChromeDriver(options);
        WebDriverWait w = new WebDriverWait(d, Duration.ofSeconds(15));

        try {
            d.get("https://automationexercise.com/login");
            Thread.sleep(3000);

            try {
                WebElement consent = d.findElement(By.xpath("html/body/div/div[2]/div[2]/div[2]/div[2]/button[1]/p"));
                consent.click();
                System.out.println(">>> Consenso cliccato");
            } catch (Exception e) {
                System.out.println(">>> Nessun popup consenso trovato");
            }

            Thread.sleep(2000);

            WebElement emailInput = w.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//input[@data-qa='login-email']")));
            WebElement passwordInput = d.findElement(By.xpath("//input[@data-qa='login-password']"));
            WebElement loginButton = d.findElement(By.xpath("//button[@data-qa='login-button']"));

            emailInput.sendKeys("debug@test.com");
            passwordInput.sendKeys("Password123!");
            loginButton.click();

            System.out.println(">>> Login cliccato!");
            Thread.sleep(5000);

        } catch (Exception e) {
            System.err.println(">>> ERRORE: " + e.getMessage());
        } finally {
            System.out.println(">>> Browser aperto per 10 secondi...");
            try { Thread.sleep(10000); } catch (Exception ignored) {}
            d.quit();
        }
    }
}