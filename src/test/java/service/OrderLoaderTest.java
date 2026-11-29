package service;

import adapter.OrderSource;
import model.Order;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class OrderLoaderTest {
    private final OrderLoader orderLoader = new OrderLoader();

    @Test
    void shouldMergeOrdersFromMultipleSourcesAndSortByTime() {
        Order order3 = new Order(LocalDateTime.of(2021, 2, 9, 12, 0),
                "Company C", 300);
        Order order1 = new Order(LocalDateTime.of(2021, 2, 9, 8, 30),
                "Company A", 100);
        Order order2 = new Order(LocalDateTime.of(2021, 2, 9, 10, 15),
                "Company B", 200);

        OrderSource firstSource = () -> List.of(order3, order1);
        OrderSource secondSource = () -> List.of(order2);

        List<Order> result = orderLoader.loadSortedOrders(List.of(firstSource, secondSource));

        assertEquals(3, result.size());
        assertEquals(List.of(order1, order2, order3), result);
    }

    @Test
    void shouldReturnEmptyListWhenSourcesAreEmpty() {
        OrderSource emptySource = List::of;

        List<Order> result = orderLoader.loadSortedOrders(List.of(emptySource));

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldThrowNpeWhenSourcesListOrElementIsNull() {
        assertThrows(NullPointerException.class, () -> orderLoader.loadSortedOrders(null));

        List<OrderSource> sourcesWithNull = Arrays.asList(() -> List.of(), null);
        assertThrows(NullPointerException.class, () -> orderLoader.loadSortedOrders(sourcesWithNull));
    }
}
