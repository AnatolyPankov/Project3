package discount;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public class SequentialDiscountStrategy implements DiscountStrategy {
    private static final BigDecimal MIN_PERCENT = BigDecimal.ZERO;
    private static final BigDecimal MAX_PERCENT = BigDecimal.valueOf(100);
    private static final BigDecimal ONE_HUNDRED = BigDecimal.valueOf(100);

    private final BigDecimal initialDiscountPercent;
    private final BigDecimal stepPercent;

    public SequentialDiscountStrategy(BigDecimal initialDiscountPercent, BigDecimal stepPercent) {
        Objects.requireNonNull(initialDiscountPercent, "Стартовая скидка не может быть null");
        Objects.requireNonNull(stepPercent, "Шаг скидки не может быть null");

        if (initialDiscountPercent.compareTo(MIN_PERCENT) < 0 || initialDiscountPercent.compareTo(MAX_PERCENT) > 0) {
            throw new IllegalArgumentException(
                    "Стартовая скидка должна быть в диапазоне от 0 до 100%, передано: " + initialDiscountPercent
            );
        }
        if (stepPercent.compareTo(MIN_PERCENT) < 0 || stepPercent.compareTo(MAX_PERCENT) > 0) {
            throw new IllegalArgumentException(
                    "Шаг скидки должен быть в диапазоне от 0 до 100%, передано: " + stepPercent
            );
        }
        this.initialDiscountPercent = initialDiscountPercent;
        this.stepPercent = stepPercent;
    }

    @Override
    public BigDecimal getDiscountFraction(int orderIndex) {
        if (orderIndex < 0) {
            throw new IllegalArgumentException("Номер заказа не может быть отрицательным: " + orderIndex);
        }
        BigDecimal reduction = stepPercent.multiply(BigDecimal.valueOf(orderIndex));
        BigDecimal currentPercent = initialDiscountPercent.subtract(reduction);
        BigDecimal clampedPercent = currentPercent.max(MIN_PERCENT);

        return clampedPercent.divide(ONE_HUNDRED, 4, RoundingMode.HALF_UP);
    }
}
