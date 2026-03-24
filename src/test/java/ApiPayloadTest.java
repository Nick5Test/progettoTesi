import com.opencsv.CSVWriter;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import service.TestAutomationService;

import java.io.FileWriter;
import java.io.IOException;

public class ApiPayloadTest {

    private static String rawJsonResponse;
    private static TestAutomationService service;

    @BeforeAll
    public static void setup() {
        System.out.println("--- INIZIALIZZAZIONE AMBIENTE ---");

        String createTableSql = "CREATE TABLE IF NOT EXISTS test_results (" +
                "execution_id VARCHAR(50) PRIMARY KEY, " +
                "test_name VARCHAR(100), " +
                "timestamp BIGINT, " +
                "status VARCHAR(20), " +
                "duration_ms DOUBLE PRECISION, " +
                "mongo_payload_id VARCHAR(50)" +
                ");";

        try {
            java.sql.Statement stmt = db.PostgresSingleton.getInstance().getConnection().createStatement();
            stmt.execute(createTableSql);
            System.out.println("🐘 Tabella 'test_results' verificata/creata con successo su PostgreSQL!");
        } catch (java.sql.SQLException e) {
            System.err.println("Errore durante la creazione della tabella: " + e.getMessage());
        }

        service = new service.TestAutomationService();

        System.out.println("\nEsecuzione chiamata API verso Automation Exercise...");
        Response response = RestAssured.get("https://automationexercise.com/api/productsList");
        rawJsonResponse = response.getBody().asString();
        System.out.println("Dimensione Payload JSON ricevuto: " + rawJsonResponse.length() + " bytes\n");
    }

    @Test
    public void testSaveToCsv() {
        System.out.println("--- TEST CSV AVVIATO ---");
        long startTime = System.currentTimeMillis();

        try (CSVWriter writer = new CSVWriter(new FileWriter("target/api_log.csv"))) {
            writer.writeNext(new String[]{"Test_Name", "Status", "Raw_Response"});
            writer.writeNext(new String[]{"ProductsListApi", "200", rawJsonResponse});
        } catch (IOException e) {
            e.printStackTrace();
        }

        long endTime = System.currentTimeMillis();
        System.out.println("⏱️ Tempo di scrittura CSV: " + (endTime - startTime) + " ms\n");
    }

    @org.testng.annotations.Test
    public void testSaveToPolyglot() {
        System.out.println("--- TEST POLYGLOT AVVIATO ---");
        long startTime = System.currentTimeMillis();

        service.processTestResult(
                "API_ProductsList_Test", // Nome del test
                "PASS",                  // Status
                150.0,                   // Durata (simulata)
                "GET /api/productsList", // Request
                rawJsonResponse,         // La response gigante!
                null,
                null
        );

        long endTime = System.currentTimeMillis();
        System.out.println("⏱️ Tempo di scrittura Polyglot (Mongo+Postgres): " + (endTime - startTime) + " ms\n");
    }
}
