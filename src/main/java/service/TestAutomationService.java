package service;

import DataAccessObject.MongoDao;
import DataAccessObject.PostgresDao;
import model.TestExecution;
import model.TestPayload;

import java.util.UUID;

public class TestAutomationService {

    private final PostgresDao postgresDao;
    private final MongoDao mongoDao;

    public TestAutomationService() {
        this.postgresDao = new PostgresDao();
        this.mongoDao = new MongoDao();
    }

    public void processTestResult(String testName, String status, double durationMs,
                                  String requestJson, String responseJson, String errorMsg, String stackTrace) {


        String executionId = "EXEC-" + UUID.randomUUID().toString();
        String mongoPayloadId = "MONGO-" + UUID.randomUUID().toString();

        TestPayload payload = TestPayload.builder()
                .id(mongoPayloadId)
                .rawRequest(requestJson)
                .rawResponse(responseJson)
                .errorMessage(errorMsg)
                .stackTrace(stackTrace)
                .build();


        TestExecution execution = TestExecution.builder()
                .executionId(executionId)
                .testName(testName)
                .timestamp(System.currentTimeMillis())
                .status(status)
                .durationMs(durationMs)
                .mongoPayloadId(mongoPayloadId)
                .build();


        try {
            mongoDao.savePayload(payload);

            postgresDao.saveTestExecution(execution);

            System.out.println("✅ Orchestrazione Polyglot completata per il test: " + testName);

        } catch (Exception e) {
            System.err.println("❌ Errore durante il salvataggio orchestrato: " + e.getMessage());
        }
    }
}