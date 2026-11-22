package adapter;

import model.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class DelimitedFileOrderAdapterTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldParsePipeDelimitedFileCorrectly() throws IOException {
        Path file = tempDir.resolve("test.txt");
        Files.write(file, List.of(
                "2021-02-09T16:00:22|Industrial|8800",
                "   ",
                "2021-02-09T08:42:59|Power Engineer|17480"
        ));

        OrderSource adapter = DelimitedFileOrderAdapter.forPipeFile(file);
        List<Order> orders = adapter.loadAll();

        assertEquals(2, orders.size());
        assertEquals(new Order(LocalDateTime.parse(
                "2021-02-09T16:00:22"), "Industrial", 8800), orders.get(0));
        assertEquals("Power Engineer", orders.get(1).companyName());
    }

    @Test
    void shouldParseHashDelimitedFileWithoutExtension() throws IOException {
        Path file = tempDir.resolve("discount_day_without_ext");
        Files.writeString(file, "2021-02-09T10:48:34#Mosque#33120\n");

        OrderSource adapter = DelimitedFileOrderAdapter.forHashFile(file);
        List<Order> orders = adapter.loadAll();

        assertEquals(1, orders.size());
        assertEquals("Mosque", orders.get(0).companyName());
        assertEquals(33120.0, orders.get(0).weightKg());
    }

    @Test
    void shouldThrowOrderParsingExceptionOnCorruptedLine() throws IOException {
        Path file = tempDir.resolve("broken.txt");
        Files.writeString(file, "2021-02-09T16:00:22|Industrial|NOT_A_NUMBER\n");

        OrderSource adapter = DelimitedFileOrderAdapter.forPipeFile(file);
        assertThrows(OrderParsingException.class, adapter::loadAll);
    }
}
