package service;

import adapter.OrderSource;
import model.Order;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class OrderLoader {
    public List<Order> loadSortedOrders(List<OrderSource> sources) {
        Objects.requireNonNull(sources, "Список источников заказов не может быть null");

        return sources.stream()
                .peek(source -> Objects.requireNonNull(source, "Источник заказов не может быть null"))
                .flatMap(source -> source.loadAll().stream())
                .sorted(Comparator.comparing(Order::orderTime))
                .toList();
    }
}
