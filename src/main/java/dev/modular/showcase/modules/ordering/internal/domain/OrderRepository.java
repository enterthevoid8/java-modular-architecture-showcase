package dev.modular.showcase.modules.ordering.internal.domain;

import dev.modular.showcase.modules.ordering.api.OrderId;

import java.util.List;
import java.util.Optional;

public interface OrderRepository {
    void save(Order order);

    Optional<Order> findById(OrderId id);

    List<Order> findAll();
}
