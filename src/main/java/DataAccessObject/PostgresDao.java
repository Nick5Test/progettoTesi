package DataAccessObject;


import db.PostgresSingleton;
import model.TestExecution;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class PostgresDao {

    public void saveTestExecution(TestExecution test) {
        String sql = "INSERT INTO test_results (execution_id, test_name, timestamp, status, duration_ms, mongo_payload_id) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = PostgresSingleton.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, test.getExecutionId());
            pstmt.setString(2, test.getTestName());
            pstmt.setLong(3, test.getTimestamp());
            pstmt.setString(4, test.getStatus());
            pstmt.setDouble(5, test.getDurationMs());
            pstmt.setString(6, test.getMongoPayloadId());

            pstmt.executeUpdate();
            System.out.println("🐘 Salvataggio su Postgres completato per: " + test.getExecutionId());

        } catch (SQLException e) {
            System.err.println("Errore durante il salvataggio su Postgres: " + e.getMessage());
        }
    }
}