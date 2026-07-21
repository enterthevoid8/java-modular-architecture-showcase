package dev.modular.showcase.modules.ordering.api;

import dev.modular.showcase.modules.customers.api.CustomerId;

import java.util.List;
import java.util.Objects;

public record PlaceOrderCommand(CustomerId customerId, List<OrderItemRequest> items) {
    public PlaceOrderCommand {
        Objects.requireNonNull(customerId, "customerId");
        items = List.copyOf(items);
        if (items.isEmpty()) {
            throw new IllegalArgumentException("An order requires at least one item");
        }
    }
}
