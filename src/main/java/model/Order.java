package model;

import java.time.LocalDateTime;
import java.util.Objects;

public record Order(
        LocalDateTime orderTime,
        String companyName,
        double weightKg
) {

    public Order {
        Objects.requireNonNull(orderTime, "Время заказа не может быть null");
        if (companyName == null || companyName.isBlank()) {
            throw new IllegalArgumentException("Название компании не может быть пустым");
        }
        if (weightKg <= 0 || Double.isNaN(weightKg) || Double.isInfinite(weightKg)) {
            throw new IllegalArgumentException("Вес цемента должен быть положительным числом, передано: " + weightKg);
        }
        companyName = companyName.trim();
    }
}
