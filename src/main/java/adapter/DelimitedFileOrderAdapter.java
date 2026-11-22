package adapter;

import model.Order;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.regex.Pattern;

public class DelimitedFileOrderAdapter implements OrderSource {
    private final Path filePath;
    private final String delimiterRegex;

    public DelimitedFileOrderAdapter(Path filePath, String delimiter) {
        this.filePath = filePath;
        this.delimiterRegex = Pattern.quote(delimiter);
    }

    public static DelimitedFileOrderAdapter forPipeFile(Path filePath) {
        return new DelimitedFileOrderAdapter(filePath, "|");
    }

    public static DelimitedFileOrderAdapter forHashFile(Path filePath) {
        return new DelimitedFileOrderAdapter(filePath, "#");
    }

    @Override
    public List<Order> loadAll() {
        try (var lines = Files.lines(filePath)) {
            return lines
                    .filter(line -> !line.isBlank())
                    .map(this::parseLine)
                    .toList();
        } catch (IOException e) {
            throw new OrderParsingException("Ошибка чтения файла: " + filePath, e);
        }
    }

    private Order parseLine(String line) {
        String[] columns = line.split(delimiterRegex);
        if (columns.length != 3) {
            throw new OrderParsingException(
                    "Ожидалось 3 колонки, но найдено " + columns.length + " в строке: " + line
            );
        }
        try {
            LocalDateTime time = LocalDateTime.parse(columns[0].trim());
            String company = columns[1].trim();
            double weight = Double.parseDouble(columns[2].trim());

            return new Order(time, company, weight);
        } catch (DateTimeParseException | NumberFormatException e) {
            throw new OrderParsingException("Некорректные данные в строке: " + line, e);
        }
    }
}
