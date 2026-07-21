package dev.modular.showcase.modules.ordering.api;

import java.util.List;
import java.util.Optional;

public interface Ordering {
    OrderSnapshot place(PlaceOrderCommand command);

    Optional<OrderSnapshot> find(OrderId orderId);

    List<OrderSnapshot> list();
}
