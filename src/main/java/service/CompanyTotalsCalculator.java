package service;

import discount.DiscountStrategy;
import model.Order;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

public class CompanyTotalsCalculator {
    private static final int MONEY_SCALE = 2;

    private final DiscountStrategy discountStrategy;
    private final BigDecimal pricePerKg;

    public CompanyTotalsCalculator(DiscountStrategy discountStrategy, BigDecimal pricePerKg) {
        this.discountStrategy = Objects.requireNonNull(discountStrategy, "Стратегия скидок не может быть null");
        this.pricePerKg = Objects.requireNonNull(pricePerKg, "Цена за кг не может быть null");

        if (pricePerKg.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Цена за кг не может быть отрицательной: " + pricePerKg);
        }
    }

    public Map<String, BigDecimal> calculate(List<Order> sortedOrders) {
        Objects.requireNonNull(sortedOrders, "Список заказов не может быть null");

        Map<String, BigDecimal> normalizedTotals = new LinkedHashMap<>();
        Map<String, String> originalNames = new HashMap<>();

        for (int i = 0; i < sortedOrders.size(); i++) {
            Order order = Objects.requireNonNull(sortedOrders.get(i), "Заказ в списке не может быть null");
            String key = order.companyName().toLowerCase();
            originalNames.putIfAbsent(key, order.companyName());

            BigDecimal discountFraction = discountStrategy.getDiscountFraction(i);
            BigDecimal multiplier = BigDecimal.ONE.subtract(discountFraction);
            BigDecimal weight = BigDecimal.valueOf(order.weightKg());

            BigDecimal orderCost = weight
                    .multiply(pricePerKg)
                    .multiply(multiplier)
                    .setScale(MONEY_SCALE, RoundingMode.HALF_UP);

            normalizedTotals.merge(key, orderCost, BigDecimal::add);
        }

        Map<String, BigDecimal> result = new LinkedHashMap<>();
        normalizedTotals.forEach((key, total) -> result.put(originalNames.get(key), total));
        return result;
    }
}
