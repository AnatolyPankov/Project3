package adapter;

import model.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;


public class FileOrderSourceTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldLoadOrdersUsingPipeLineParser() throws IOException {
        Path file = tempDir.resolve("discount_day.txt");
        Files.write(file, List.of(
                "2021-02-09T16:00:22|Industrial|8800",
                "   ",
                "2021-02-09T08:42:59|Power Engineer|17480"
        ));

        OrderSource source = new FileOrderSource(file, new PipeLineParser());
        List<Order> orders = source.loadAll();

        assertEquals(2, orders.size());
        assertEquals(new Order(LocalDateTime.parse("2021-02-09T16:00:22"), "Industrial",
                8800), orders.get(0));
    }

    @Test
    void shouldLoadOrdersUsingHashLineParser() throws IOException {
        Path file = tempDir.resolve("discount_day_without_ext");
        Files.writeString(file, "2021-02-09T10:48:34#Mosque#33120\n");

        OrderSource source = new FileOrderSource(file, new HashLineParser());
        List<Order> orders = source.loadAll();

        assertEquals(1, orders.size());
        assertEquals("Mosque", orders.get(0).companyName());
    }

    @Test
    void shouldThrowExceptionWhenWrongParserUsedForFile() throws IOException {
        Path file = tempDir.resolve("wrong_format.txt");
        Files.writeString(file, "2021-02-09T16:00:22#Industrial#8800\n");

        // Передаем PipeLineParser для файла с '#'
        OrderSource source = new FileOrderSource(file, new PipeLineParser());
        assertThrows(OrderParsingException.class, source::loadAll);
    }
}
