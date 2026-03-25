import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;

import java.io.FileReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DataSourceManager {

    public static class UserData {
        public String email;
        public String password;
        public UserData(String email, String password) { this.email = email; this.password = password; }
    }

    public static List<UserData> getUsersFromCSV() {
        List<UserData> users = new ArrayList<>();
        try (CSVReader reader = new CSVReader(new FileReader("users_data.csv"))) {
            reader.readNext(); // Salta l'header
            String[] line;
            while ((line = reader.readNext()) != null) {
                // Controllo essenziale: Assicurati che la riga abbia almeno 2 colonne prima di leggerle!
                if (line.length >= 2) {
                    users.add(new UserData(line[0], line[1]));
                } else {
                    System.out.println("⚠️ Riga CSV malformata saltata (meno di 2 colonne): " + String.join(",", line));
                }
            }
        } catch (IOException | CsvValidationException e) {
            System.err.println("❌ Errore critico durante la lettura del CSV: " + e.getMessage());
            e.printStackTrace();
        }
        return users;
    }

    public static List<UserData> getUsersFromDB() {
        List<UserData> users = new ArrayList<>();
        try {
            Connection conn = db.PostgresSingleton.getInstance().getConnection();

            // TRUCCO FONDAMENTALE: Salviamo lo stato precedente e forziamo l'Auto-Commit a TRUE.
            // In questo modo, un errore su una riga (es. utente 5) NON blocca la transazione per le righe successive.
            boolean originalAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(true);

            Statement stmt = conn.createStatement();

            // FORZATURA PULIZIA: Facciamo droppare la tabella a Java sul DB corretto
            // Così siamo sicuri al 100% di cancellare i 4 utenti incastrati dalla run precedente
            stmt.execute("DROP TABLE IF EXISTS users");

            // Setup iniziale: Creiamo la tabella aggiungendo anche il controllo di validità sulla password (non vuota)
            stmt.execute("CREATE TABLE users (email VARCHAR(100) PRIMARY KEY, password VARCHAR(100) NOT NULL CHECK (length(password) > 0), status VARCHAR(20))");

            System.out.println("🐘 Popolamento tabella 'users' su Postgres dalla baseline CSV...");
            List<UserData> csvUsers = getUsersFromCSV();

            String sql = "INSERT INTO users (email, password, status) VALUES (?, ?, 'Active')";

            for (UserData u : csvUsers) {
                // Creiamo un nuovo PreparedStatement per ogni iterazione per garantire totale isolamento in caso di crash
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, u.email);
                    ps.setString(2, u.password);
                    ps.executeUpdate();
                } catch (java.sql.SQLException e) {
                    // Intercetta l'errore del SINGOLO utente (es. duplicato o password vuota) e lo salta.
                    System.out.println("⚠️ Scartato utente dal DB: [" + u.email + "] - Motivo: Violazione Integrità Dati (Duplicato o Errato)");
                }
            }

            // Ripristiniamo lo stato dell'Auto-Commit
            conn.setAutoCommit(originalAutoCommit);

            // Lettura effettiva dal DB per il test
            ResultSet rs = stmt.executeQuery("SELECT email, password FROM users");
            while (rs.next()) {
                users.add(new UserData(rs.getString("email"), rs.getString("password")));
            }
        } catch (Exception e) {
            System.err.println("❌ Errore durante l'interazione con Postgres: " + e.getMessage());
            e.printStackTrace();
        }
        return users;
    }
}