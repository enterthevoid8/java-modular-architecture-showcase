package dev.modular.showcase.modules.customers.api;

import dev.modular.showcase.shared.kernel.DomainEvent;

import java.time.Instant;

public record CustomerRegistered(CustomerId customerId, String email, Instant occurredAt) implements DomainEvent {
}
