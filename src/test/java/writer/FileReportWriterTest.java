package writer;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class FileReportWriterTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldWriteFormattedCompanyTotalsToFilePreservingOrder() throws IOException {
        Path outputFile = tempDir.resolve("file.txt");
        ReportWriter<String, BigDecimal> writer = new FileReportWriter(outputFile);

        Map<String, BigDecimal> companyTotals = new LinkedHashMap<>();
        companyTotals.put("Industrial", new BigDecimal("44000.00"));
        companyTotals.put("Power Engineer", new BigDecimal("194530.5"));
        companyTotals.put("Mosque", new BigDecimal("198720.126")); // Проверка округления HALF_UP

        writer.write(companyTotals);

        assertTrue(Files.exists(outputFile));
        List<String> lines = Files.readAllLines(outputFile);

        assertEquals(List.of(
                "Industrial - 44000.00",
                "Power Engineer - 194530.50",
                "Mosque - 198720.13"
        ), lines);
    }

    @Test
    void shouldCreateEmptyFileWhenTotalsMapIsEmpty() throws IOException {
        Path outputFile = tempDir.resolve("empty_file.txt");
        ReportWriter<String, BigDecimal> writer = new FileReportWriter(outputFile);

        writer.write(Map.of());

        assertTrue(Files.exists(outputFile));
        assertTrue(Files.readAllLines(outputFile).isEmpty());
    }

    @Test
    void shouldThrowExceptionWhenPathIsDirectory() {
        ReportWriter<String, BigDecimal> writer = new FileReportWriter(tempDir);

        assertThrows(RuntimeException.class, () -> writer.write(Map.of("Company A", BigDecimal.TEN)));
    }
}
