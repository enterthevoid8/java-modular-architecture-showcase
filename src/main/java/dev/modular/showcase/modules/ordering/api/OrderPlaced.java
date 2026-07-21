package dev.modular.showcase.modules.ordering.api;

import dev.modular.showcase.modules.customers.api.CustomerId;
import dev.modular.showcase.shared.kernel.DomainEvent;
import dev.modular.showcase.shared.kernel.Money;

import java.time.Instant;

public record OrderPlaced(OrderId orderId, CustomerId customerId, Money total, Instant occurredAt) implements DomainEvent {
}
