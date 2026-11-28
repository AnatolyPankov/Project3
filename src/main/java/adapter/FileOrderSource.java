package adapter;

import model.Order;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

public class FileOrderSource implements OrderSource {
    private final Path filePath;
    private final LineParser lineParser;

    public FileOrderSource(Path filePath, LineParser lineParser) {
        this.filePath = Objects.requireNonNull(filePath, "Путь к файлу не может быть null");
        this.lineParser = Objects.requireNonNull(lineParser, "Парсер строк не может быть null");
    }

    @Override
    public List<Order> loadAll() {
        try (var lines = Files.lines(filePath)) {
            return lines
                    .filter(line -> !line.isBlank())
                    .map(lineParser::parse)
                    .toList();
        } catch (IOException e) {
            throw new OrderParsingException("Ошибка при чтении файла: " + filePath, e);
        }
    }
}
