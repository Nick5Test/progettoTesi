package db;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import lombok.Getter;

public class MongoSingleton {

    private static MongoSingleton instance;

    @Getter
    private MongoClient mongoClient;

    @Getter
    private MongoDatabase database;

    private final String CONNECTION_STRING = "mongodb://admin:password@localhost:27017/";
    private final String DB_NAME = "testdb";

    private MongoSingleton() {
        try {
            this.mongoClient = MongoClients.create(CONNECTION_STRING);
            this.database = mongoClient.getDatabase(DB_NAME);

            System.out.println("🍃 Connessione a MongoDB stabilita con successo via Singleton!");
        } catch (Exception e) {
            System.err.println("Errore di connessione a MongoDB: " + e.getMessage());
        }
    }

    public static MongoSingleton getInstance() {
        if (instance == null) {
            instance = new MongoSingleton();
        }
        return instance;
    }
}
