import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class DataGenerator {

    private static final String CSV_FILE_PATH = "users_data.csv";
    private static final int TOTAL_RECORDS = 50;

    public static void main(String[] args) {
        System.out.println("Inizio generazione file CSV: " + CSV_FILE_PATH);

        try (PrintWriter writer = new PrintWriter(new FileWriter(CSV_FILE_PATH))) {

            writer.println("name,email,password");

            for (int i = 1; i <= TOTAL_RECORDS; i++) {
                String name = "TestUser" + i;
                String email = "user" + i + "@test.com";
                String password = "Password" + i + "!";

                if (i == 2) {
                    password = "";
                }
                if (i == 5) {
                    email = "user1@test.com"; // Stessa email del record 1
                }
                writer.println(name + "," + email + "," + password);
            }

            System.out.println("Generazione completata! Creati " + TOTAL_RECORDS + " record.");
            System.out.println("Anomalie inserite con successo alla riga 2 e alla riga 5.");

        } catch (IOException e) {
            System.err.println("Errore durante la creazione del file CSV: " + e.getMessage());
        }
    }
}