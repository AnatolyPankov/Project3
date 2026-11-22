package discount;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class SequentialDiscountStrategyTest {

    @Test
    void shouldCalculateDecreasingDiscountCorrectly() {
        DiscountStrategy strategy = new SequentialDiscountStrategy(
                new BigDecimal("50"),
                new BigDecimal("5")
        );
        assertEquals(0, new BigDecimal("0.50").compareTo(strategy.getDiscountFraction(0)));
        assertEquals(0, new BigDecimal("0.45").compareTo(strategy.getDiscountFraction(1)));
        assertEquals(0, new BigDecimal("0.05").compareTo(strategy.getDiscountFraction(9)));
        assertEquals(0, BigDecimal.ZERO.compareTo(strategy.getDiscountFraction(10)));
        assertEquals(0, BigDecimal.ZERO.compareTo(strategy.getDiscountFraction(14)));
    }

    @Test
    void shouldThrowExceptionWhenPercentOutOfBounds() {
        assertThrows(IllegalArgumentException.class, () ->
                new SequentialDiscountStrategy(new BigDecimal("101"), new BigDecimal("5")));
        assertThrows(IllegalArgumentException.class, () ->
                new SequentialDiscountStrategy(new BigDecimal("-1"), new BigDecimal("5")));
        assertThrows(IllegalArgumentException.class, () ->
                new SequentialDiscountStrategy(new BigDecimal("50"), new BigDecimal("-5")));
    }

    @Test
    void shouldThrowExceptionWhenOrderIndexIsNegative() {
        DiscountStrategy strategy = new SequentialDiscountStrategy(new BigDecimal("50"), new BigDecimal("5"));
        assertThrows(IllegalArgumentException.class, () -> strategy.getDiscountFraction(-1));
    }
}
