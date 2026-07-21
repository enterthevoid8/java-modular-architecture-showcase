package dev.modular.showcase.modules.ordering.internal.domain;

import dev.modular.showcase.modules.customers.api.CustomerId;
import dev.modular.showcase.modules.ordering.api.OrderId;
import dev.modular.showcase.modules.ordering.api.OrderSnapshot;
import dev.modular.showcase.shared.kernel.Money;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

public final class Order {
    private final OrderId id;
    private final CustomerId customerId;
    private final List<OrderLine> lines;
    private final Money total;
    private final Instant placedAt;

    public Order(OrderId id, CustomerId customerId, List<OrderLine> lines, Instant placedAt) {
        this.id = Objects.requireNonNull(id, "id");
        this.customerId = Objects.requireNonNull(customerId, "customerId");
        this.lines = List.copyOf(lines);
        if (this.lines.isEmpty()) {
            throw new IllegalArgumentException("Order requires at least one line");
        }
        this.placedAt = Objects.requireNonNull(placedAt, "placedAt");
        Money first = this.lines.get(0).reservation().lineTotal();
        Money calculated = Money.zero(first.currency());
        for (OrderLine line : this.lines) {
            calculated = calculated.add(line.reservation().lineTotal());
        }
        this.total = calculated;
    }

    public OrderId id() {
        return id;
    }

    public Money total() {
        return total;
    }

    public OrderSnapshot snapshot() {
        return new OrderSnapshot(id, customerId, lines.stream().map(OrderLine::view).toList(), total, placedAt);
    }
}
