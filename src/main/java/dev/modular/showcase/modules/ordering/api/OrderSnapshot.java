package dev.modular.showcase.modules.ordering.api;

import dev.modular.showcase.modules.customers.api.CustomerId;
import dev.modular.showcase.shared.kernel.Money;

import java.time.Instant;
import java.util.List;

public record OrderSnapshot(
        OrderId id,
        CustomerId customerId,
        List<OrderLineView> lines,
        Money total,
        Instant placedAt
) {
    public OrderSnapshot {
        lines = List.copyOf(lines);
    }
}
