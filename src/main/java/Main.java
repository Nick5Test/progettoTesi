
import service.TestAutomationService;

public class Main {

    public static void main(String[] args) {

        System.out.println("--- AVVIO FRAMEWORK DI TEST AUTOMATION ---");

        TestAutomationService service = new TestAutomationService();

        System.out.println("\n[SIMULAZIONE 1] Esecuzione di un test completato con successo (PASS)...");
        service.processTestResult(
                "Test_Login_Valid_Credentials",
                "PASS",
                124.5,
                "{\"username\": \"admin\", \"password\": \"12345\"}",
                "{\"status\": 200, \"message\": \"Login OK\"}",
                null,
                null
        );

        System.out.println("\n[SIMULAZIONE 2] Esecuzione di un test fallito (FAIL) con log pesanti...");
        String heavyStackTrace = "java.lang.NullPointerException: Cannot invoke \"Cart.addItem()\" because \"userCart\" is null\n" +
                "\tat it.azienda.ecommerce.CartService.addToCart(CartService.java:42)\n" +
                "\tat it.azienda.ecommerce.TestCart.testAdd(TestCart.java:18)\n" +
                "\t... 15 more";

        String heavyRequest = "{\"userId\": 999, \"productId\": \"PROD-XYZ\", \"quantity\": 1}";
        String heavyResponse = "{\"status\": 500, \"error\": \"Internal Server Error\"}";

        service.processTestResult(
                "Test_Add_To_Cart_Null_Pointer",
                "FAIL",
                850.2,
                heavyRequest,
                heavyResponse,
                "Errore fatale: carrello utente inesistente",
                heavyStackTrace
        );

        System.out.println("\n--- ESECUZIONE COMPLETATA ---");
        System.out.println("Verifica ora i database tramite DBeaver o MongoDB Compass!");
    }
}