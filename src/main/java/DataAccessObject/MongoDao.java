package DataAccessObject;


import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import db.MongoSingleton;
import model.TestPayload;
import org.bson.Document;

public class MongoDao {
    public void savePayload(TestPayload payload) {

        MongoDatabase db = MongoSingleton.getInstance().getDatabase();
        MongoCollection<Document> collection = db.getCollection("test_payloads");

        Document doc = new Document("_id", payload.getId())
                .append("rawRequest", payload.getRawRequest())
                .append("rawResponse", payload.getRawResponse())
                .append("errorMessage", payload.getErrorMessage())
                .append("stackTrace", payload.getStackTrace());

        try {
            collection.insertOne(doc);
            System.out.println("🍃 Salvataggio su MongoDB completato per payload: " + payload.getId());
        } catch (Exception e) {
            System.err.println("Errore durante il salvataggio su Mongo: " + e.getMessage());
        }
    }
}
