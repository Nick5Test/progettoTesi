import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static org.junit.jupiter.api.Assertions.fail;

public class TC03_FailureManagementTest extends BaseTest {

    private service.TestAutomationService polyglotService = new service.TestAutomationService();

    @Test
    public void testIntentionalFailureAndPolyglotSave() {
        System.out.println("=== Esecuzione TC03: Gestione Fallimenti e Salvataggio Polyglot ===");
        long startTime = System.currentTimeMillis();
        String pageSource = "";
        String status = "PASS";

        try {
            System.out.println("🌐 Navigazione verso Automation Exercise...");
            driver.get("https://automationexercise.com/");
            Thread.sleep(5000);
            WebElement acconsentButton = driver.findElement(By.xpath("html/body/div/div[2]/div[2]/div[2]/div[2]/button[1]/p"));
            acconsentButton.click();

            System.out.println("🔍 Ricerca di un elemento inesistente per forzare il fallimento (Timeout)...");
            // bottone inesistente per forzare l'eccezione
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//button[@id='bottone-finto']")));

        } catch (TimeoutException e) {
            System.err.println("❌ Fallimento catturato come previsto: Elemento UI mancante.");
            status = "FAILED";
            //cattura del dom
            pageSource = driver.getPageSource();

        } catch (Exception e) {
            status = "ERROR";
            pageSource = e.getMessage();
        } finally {
            long duration = System.currentTimeMillis() - startTime;
            System.out.println("\n🚀 TRASFERIMENTO DATI ALL'ARCHITETTURA POLYGLOT 🚀");

            //salvataggio log destrutturato in Mongo e i metadati relazionali in Postgres
            polyglotService.processTestResult(
                    "TC03_FailureManagement",
                    status,
                    (double) duration,
                    "Ricerca Elemento UI inesistente",
                    pageSource, //OM della pagina web
                    null,
                    null
            );

            System.out.println("✅ Test TC03 completato.");
        }
    }
}