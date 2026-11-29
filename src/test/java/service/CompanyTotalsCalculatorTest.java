package service;

import discount.DiscountStrategy;
import discount.SequentialDiscountStrategy;
import model.Order;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CompanyTotalsCalculatorTest {

    @Test
    void shouldCalculateTotalsWithDecreasingDiscount() {
        DiscountStrategy strategy = new SequentialDiscountStrategy(new BigDecimal("50"), new BigDecimal("5"));
        CompanyTotalsCalculator calculator = new CompanyTotalsCalculator(strategy, new BigDecimal("10"));

        List<Order> sortedOrders = List.of(
                new Order(LocalDateTime.of(2021, 2, 9, 9, 0),
                        "Company A", 2000),  // 50% -> 10000.00
                new Order(LocalDateTime.of(2021, 2, 9, 10, 0),
                        "Company B", 1000), // 45% -> 5500.00
                new Order(LocalDateTime.of(2021, 2, 9, 11, 0),
                        "Company A", 1000)  // 40% -> 6000.00
        );

        Map<String, BigDecimal> totals = calculator.calculate(sortedOrders);

        assertEquals(2, totals.size());
        assertEquals(0, new BigDecimal("16000.00").compareTo(totals.get("Company A")));
        assertEquals(0, new BigDecimal("5500.00").compareTo(totals.get("Company B")));
    }
}
