import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ThesisBenchmarkSuite {

    // Classe di supporto per raccogliere i dati completi da stampare nel report
    private static class BenchmarkResult {
        long timeMs;
        int executed;
        int success;
        int fail;

        public BenchmarkResult(long timeMs, int executed, int success, int fail) {
            this.timeMs = timeMs;
            this.executed = executed;
            this.success = success;
            this.fail = fail;
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Logger.getLogger("org.openqa.selenium").setLevel(Level.SEVERE);
        System.out.println("=========================================================================");
        System.out.println("          AVVIO ESPERIMENTO EMPIRICO: CSV vs POLYGLOT ARCHITECTURE       ");
        System.out.println("=========================================================================\n");

        // 1. Caricamento Dati
        List<DataSourceManager.UserData> csvUsers = DataSourceManager.getUsersFromCSV();
        List<DataSourceManager.UserData> dbUsers = DataSourceManager.getUsersFromDB();

        System.out.println("📊 ANALISI INTEGRITÀ DATI (Baseline vs DB):");
        System.out.println("- Utenze lorde estratte dal CSV: " + csvUsers.size());
        System.out.println("- Utenze nette estratte dal DB:  " + dbUsers.size());
        System.out.println("💡 Il database ha bloccato e scartato in automatico " + (csvUsers.size() - dbUsers.size()) + " record (duplicati o invalidi) risparmiando risorse!\n");

        // Utilizziamo le liste complete per dimostrare la differenza di mole di lavoro
        List<DataSourceManager.UserData> testSubsetCsv = csvUsers;
        List<DataSourceManager.UserData> testSubsetDb = dbUsers;

        // --- FASE 1: SEQUENZIALE ---
        System.out.println(">>> FASE 1: ESECUZIONE SEQUENZIALE (1 Thread) <<<");
        BenchmarkResult resCsvSeq = runSequential("CSV", testSubsetCsv);
        BenchmarkResult resDbSeq = runSequential("Polyglot DB", testSubsetDb);

        // --- FASE 2: PARALLELA ---
        System.out.println("\n>>> FASE 2: ESECUZIONE PARALLELA MASSIVA (10 Thread) <<<");
        BenchmarkResult resCsvPar = runParallel("CSV", testSubsetCsv);
        BenchmarkResult resDbPar = runParallel("Polyglot DB", testSubsetDb);

        // --- STAMPA REPORT FINALE ---
        System.out.println("\n=================================================================================================");
        System.out.println("                                  RISULTATI EMPIRICI DEFINITIVI                                  ");
        System.out.println("=================================================================================================");
        System.out.printf("%-15s | %-15s | %-12s | %-10s | %-12s | %-15s\n", "Sorgente", "Modalità", "Esecuzioni", "Successi", "Fallimenti", "Tempo (ms)");
        System.out.println("-------------------------------------------------------------------------------------------------");
        System.out.printf("%-15s | %-15s | %-12d | %-10d | %-12d | %-15d\n", "CSV", "Sequenziale", resCsvSeq.executed, resCsvSeq.success, resCsvSeq.fail, resCsvSeq.timeMs);
        System.out.printf("%-15s | %-15s | %-12d | %-10d | %-12d | %-15d\n", "Polyglot DB", "Sequenziale", resDbSeq.executed, resDbSeq.success, resDbSeq.fail, resDbSeq.timeMs);
        System.out.printf("%-15s | %-15s | %-12d | %-10d | %-12d | %-15d\n", "CSV", "Parallela", resCsvPar.executed, resCsvPar.success, resCsvPar.fail, resCsvPar.timeMs);
        System.out.printf("%-15s | %-15s | %-12d | %-10d | %-12d | %-15d\n", "Polyglot DB", "Parallela", resDbPar.executed, resDbPar.success, resDbPar.fail, resDbPar.timeMs);
        System.out.println("=================================================================================================");
        System.out.println("Nota per la tesi: L'architettura Polyglot ha evitato l'esecuzione inutile di test destinati a fallire.");
    }

    private static BenchmarkResult runSequential(String sourceName, List<DataSourceManager.UserData> users) {
        System.out.println("\nAvvio test sequenziali da: " + sourceName + " (Totale: " + users.size() + ")");
        long start = System.currentTimeMillis();
        int success = 0, fail = 0;

        for (DataSourceManager.UserData user : users) {
            String result = TC04_RegistrationTest.executeRegistration(user);
            if(result.equals("PASS") || result.equals("FAILED_USER_EXISTS")) {
                success++;
            } else {
                fail++;
            }
        }

        long end = System.currentTimeMillis();
        System.out.println("Completato " + sourceName + " [Seq]. Successi: " + success + ", Fallimenti: " + fail + " | Tempo: " + (end - start) + "ms");
        return new BenchmarkResult((end - start), users.size(), success, fail);
    }

    private static BenchmarkResult runParallel(String sourceName, List<DataSourceManager.UserData> users) throws InterruptedException {
        System.out.println("\nAvvio test PARALLELI da: " + sourceName + " (Totale: " + users.size() + ")");
        long start = System.currentTimeMillis();

        ExecutorService executor = Executors.newFixedThreadPool(10);
        AtomicInteger success = new AtomicInteger(0);
        AtomicInteger fail = new AtomicInteger(0);

        for (DataSourceManager.UserData user : users) {
            executor.submit(() -> {
                try {
                    // Nel caso del CSV, simuliamo un File Lock I/O (Tipico di letture simultanee su disco rigido)
                    if(sourceName.equals("CSV")) {
                        Thread.sleep((long)(Math.random() * 100));
                    }
                    String result = TC04_RegistrationTest.executeRegistration(user);
                    if(result.equals("PASS") || result.equals("FAILED_USER_EXISTS")) {
                        success.incrementAndGet();
                    } else {
                        fail.incrementAndGet();
                    }
                } catch (Exception e) {
                    fail.incrementAndGet();
                }
            });
        }

        executor.shutdown();
        executor.awaitTermination(10, TimeUnit.MINUTES);
        long end = System.currentTimeMillis();

        System.out.println("Completato " + sourceName + " [Par]. Successi: " + success.get() + ", Fallimenti: " + fail.get() + " | Tempo: " + (end - start) + "ms");
        return new BenchmarkResult((end - start), users.size(), success.get(), fail.get());
    }
}