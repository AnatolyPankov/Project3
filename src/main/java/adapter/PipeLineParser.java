package adapter;

import model.Order;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Objects;

public class PipeLineParser implements LineParser {

    @Override
    public Order parse(String line) {
        Objects.requireNonNull(line, "Строка для разбора не может быть null");
        String[] columns = line.split("\\|");
        if (columns.length != 3) {
            throw new OrderParsingException(
                    "Ожидалось 3 колонки (разделитель '|'), найдено " + columns.length + " в строке: " + line
            );
        }
        try {
            LocalDateTime time = LocalDateTime.parse(columns[0].trim());
            String company = columns[1].trim();
            double weight = Double.parseDouble(columns[2].trim());

            return new Order(time, company, weight);
        } catch (DateTimeParseException | IllegalArgumentException e) {
            throw new OrderParsingException("Ошибка разбора строки формата '|': " + line, e);
        }
    }
}
