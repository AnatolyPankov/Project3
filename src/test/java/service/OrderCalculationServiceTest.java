package service;

import adapter.OrderSource;
import discount.DiscountStrategy;
import discount.SequentialDiscountStrategy;
import model.Order;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class OrderCalculationServiceTest {

    @Test
    void shouldSortByTimeApplyDecreasingDiscountAndSumByCompany() {
        DiscountStrategy strategy = new SequentialDiscountStrategy(new BigDecimal("50"), new BigDecimal("5"));
        OrderCalculationService service = new OrderCalculationService(strategy, new BigDecimal("10"));

        OrderSource source1 = () -> List.of(
                new Order(LocalDateTime.of(
                        2021, 2, 9, 10, 0), "Company B", 1000)
        );

        OrderSource source2 = () -> List.of(
                new Order(LocalDateTime.of(
                        2021, 2, 9, 11, 0), "Company A", 1000),
                new Order(LocalDateTime.of(
                        2021, 2, 9, 9, 0), "Company A", 2000)
        );

        Map<String, BigDecimal> totals = service.calculateCompanyTotals(List.of(source1, source2));

        assertEquals(2, totals.size());
        assertEquals(0, new BigDecimal("16000.00").compareTo(totals.get("Company A")));
        assertEquals(0, new BigDecimal("5500.00").compareTo(totals.get("Company B")));
    }

    @Test
    void shouldMergeCompaniesIgnoringCase() {
        DiscountStrategy strategy = new SequentialDiscountStrategy(new BigDecimal("50"), new BigDecimal("10"));
        OrderCalculationService service = new OrderCalculationService(strategy, new BigDecimal("10"));

        OrderSource source = () -> List.of(
                new Order(LocalDateTime.of(
                        2021, 2, 9, 9, 0),
                        "Industrial", 100), // 100 * 10 * 0.5 = 500
                new Order(LocalDateTime.of(
                        2021, 2, 9, 10, 0),
                        "INDUSTRIAL", 100) // 100 * 10 * 0.6 = 600
        );

        Map<String, BigDecimal> totals = service.calculateCompanyTotals(List.of(source));

        assertEquals(1, totals.size());
        assertEquals(0, new BigDecimal("1100.00").compareTo(totals.get("Industrial")));
    }

    @Test
    void shouldThrowNpeWhenArgumentsAreNull() {
        DiscountStrategy strategy = new SequentialDiscountStrategy(new BigDecimal("50"), new BigDecimal("5"));

        assertThrows(NullPointerException.class, () -> new OrderCalculationService(null, BigDecimal.TEN));
        assertThrows(NullPointerException.class, () -> new OrderCalculationService(strategy, null));

        OrderCalculationService service = new OrderCalculationService(strategy, BigDecimal.TEN);
        assertThrows(NullPointerException.class, () -> service.calculateCompanyTotals(null));
    }
}
