package db;
import lombok.Getter;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class PostgresSingleton {

    private static PostgresSingleton instance;

    @Getter
    private Connection connection;

    private final String URL = "jdbc:postgresql://127.0.0.1:5432/testdb";
    private final String USER = "admin";
    private final String PASSWORD = "password";

    private PostgresSingleton() {
        try {
            this.connection = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("🐘 Connessione a PostgreSQL stabilita con successo via Singleton!");
        } catch (SQLException e) {
            System.err.println("Errore di connessione a Postgres: " + e.getMessage());
        }
    }

    public static PostgresSingleton getInstance() {
        if (instance == null) {
            instance = new PostgresSingleton();
        } else {
            try {
                if (instance.getConnection().isClosed()) {
                    instance = new PostgresSingleton();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return instance;
    }

}
