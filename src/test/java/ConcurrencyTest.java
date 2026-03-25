import com.opencsv.CSVReader;
import com.opencsv.CSVWriter;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.fail;

public class ConcurrencyTest {

    @Test
    public void test1_DataIntegrity_Selenium() {
        System.out.println("--- SCENARIO 1: DATA INTEGRITY CON SELENIUM (Falsi Positivi) ---");

        WebDriver driver = null;

        try (CSVReader reader = new CSVReader(new FileReader("users_data.csv"))) {
            reader.readNext();
            reader.readNext();
            String[] utenteCorrotto = reader.readNext();

            String email = utenteCorrotto[0];
            String password = utenteCorrotto[1];

            System.out.println("Utente estratto dal CSV: " + email);
            System.out.println("Password estratta dal CSV: [" + password + "]");

            ChromeOptions options = new ChromeOptions();
            options.addArguments("--headless");
            driver = new ChromeDriver(options);
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

            System.out.println("Navigazione verso Automation Exercise...");
            driver.get("https://automationexercise.com/login");

            System.out.println("Tentativo di inserimento credenziali...");

            WebElement emailInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//input[@data-qa='login-email']")));
            emailInput.sendKeys(email);

            WebElement passwordInput = driver.findElement(By.xpath("//input[@data-qa='login-password']"));
            if(password == null || password.isEmpty()){
                System.err.println("❌ IL DATO DAL CSV E' CORROTTO! Selenium non può procedere o il login fallirà inevitabilmente.");
                // Simuliamo l'eccezione che un framework lancerebbe
                throw new IllegalArgumentException("Keys to send should be a not null CharSequence");
            }

            passwordInput.sendKeys(password);

            WebElement loginButton = driver.findElement(By.xpath("//button[@data-qa='login-button']"));
            loginButton.click();

        } catch (Exception e) {
            System.err.println("\n--- CRASH DEL TEST CATTURATO ---");
            System.err.println("Eccezione: " + e.toString());
            System.err.println("Analisi: Il test Automation Exercise è fallito NON per un bug del sito, ma perché il CSV ha fornito un dato inconsistente (assenza di vincoli NOT NULL).");

            // Facciamo fallire esplicitamente il test JUnit per dimostrare il Falso Positivo
            fail("Test fallito a causa di Data Integrity nel CSV: " + e.getMessage());
        } finally {
            if (driver != null) {
                driver.quit(); // Chiudiamo il browser
            }
        }
    }

    @Test
    public void test2_FileLockingAndConcurrency() throws InterruptedException {
        System.out.println("\n--- SCENARIO 2: CONCORRENZA E FILE LOCKING ---");

        int numberOfThreads = 10;
        ExecutorService executor = Executors.newFixedThreadPool(numberOfThreads);

        System.out.println("Lancio di " + numberOfThreads + " test paralleli che cercano di aggiornare il CSV...");

        for (int i = 0; i < numberOfThreads; i++) {
            final int threadId = i;
            executor.submit(() -> {
                try {
                    CSVWriter writer = new CSVWriter(new FileWriter("users_data.csv", true));
                    writer.writeNext(new String[]{"log_test_" + threadId, "PASS", "Data Updated"});
                    writer.close();
                    System.out.println("✅ Thread " + threadId + " è riuscito a scrivere.");
                } catch (IOException e) {
                    System.err.println("💥 Thread " + threadId + " BLOCCATO (IOException): " + e.getMessage());
                }
            });
        }

        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.SECONDS);
        System.out.println("--- FINE TEST DI CONCORRENZA ---");
    }
}