package dev.modular.showcase.modules.ordering.internal.infrastructure;

import dev.modular.showcase.modules.ordering.api.OrderId;
import dev.modular.showcase.modules.ordering.internal.domain.Order;
import dev.modular.showcase.modules.ordering.internal.domain.OrderRepository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class InMemoryOrderRepository implements OrderRepository {
    private final Map<OrderId, Order> orders = new LinkedHashMap<>();

    @Override
    public synchronized void save(Order order) {
        orders.put(order.id(), order);
    }

    @Override
    public synchronized Optional<Order> findById(OrderId id) {
        return Optional.ofNullable(orders.get(id));
    }

    @Override
    public synchronized List<Order> findAll() {
        return new ArrayList<>(orders.values());
    }
}
