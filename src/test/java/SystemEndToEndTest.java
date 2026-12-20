import ds.CustomSortedList;
import service.ProcessingService;
import java.util.Locale;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class SystemEndToEndTest {
    private final CustomSortedList list = new CustomSortedList();
    private final ProcessingService service = new ProcessingService(list);

    @BeforeEach
    void useUSNumbers() {
        previous = Locale.getDefault(Locale.Category.FORMAT);
        Locale.setDefault(Locale.Category.FORMAT, Locale.US);
    }

    private Locale previous;

    @AfterEach
    void restoreNumbers() {
        Locale.setDefault(Locale.Category.FORMAT, previous);
    }

    @Test
    void S01_emptyReport() {
        String report = Main.generateFormattedReport(service);
        assertTrue(report.contains("No valid records found"));
        assertTrue(report.contains("Processed: 0"));
        assertTrue(report.contains("$0.00"));
    }

    @Test
    void S02_singleReport() {
        service.processAndStore(7, "Meter", 1.5);
        String report = Main.generateFormattedReport(service);
        assertTrue(report.contains("ID: 007"));
        assertTrue(report.contains("Meter"));
        assertTrue(report.contains("$1.50"));
    }

    @Test
    void S03_sortedReport() {
        service.processAndStore(9, "B", 10);
        service.processAndStore(3, "A", 20);
        String report = Main.generateFormattedReport(service);
        assertTrue(report.contains("Record 1: [ID: 003"));
        assertTrue(report.contains("Record 2: [ID: 009"));
        assertTrue(report.contains("$30.00"));
    }

    @Test
    void S04_continueAfterError() {
        service.processAndStore(-1, "Bad", 99);
        service.processAndStore(1, "Good", 5);
        String report = Main.generateFormattedReport(service);
        assertFalse(report.contains("Bad"));
        assertTrue(report.contains("Good"));
        assertTrue(report.contains("Processed: 1"));
        assertTrue(report.contains("$5.00"));
    }

    @Test
    void S05_duplicateReport() {
        service.processAndStore(5, "A", 8);
        service.processAndStore(5, "Copy", 40);
        String report = Main.generateFormattedReport(service);
        assertTrue(report.contains("Processed: 1"));
        assertFalse(report.contains("Copy"));
        assertTrue(report.contains("$8.00"));
    }

    @Test
    void S06_demoFile(@org.junit.jupiter.api.io.TempDir Path folder) throws Exception {
        String javaPath = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        Path classes = Path.of(Main.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        Process demo = new ProcessBuilder(javaPath, "-Duser.language=en", "-Duser.country=US",
                "-cp", classes.toString(), "Main").directory(folder.toFile())
                .redirectErrorStream(true)
                .redirectOutput(folder.resolve("demo.log").toFile())
                .start();
        assertEquals(0, demo.waitFor());
        String report = Files.readString(folder.resolve("System_Execution_Report.txt"));
        assertTrue(report.contains("Processed: 3"));
        assertTrue(report.contains("$425.75"));
        Files.createDirectories(Path.of("target"));
        Files.copy(folder.resolve("System_Execution_Report.txt"),
                Path.of("target", "System_Execution_Report.txt"),
                java.nio.file.StandardCopyOption.REPLACE_EXISTING);
    }
}
