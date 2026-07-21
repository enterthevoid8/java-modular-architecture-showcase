package dev.modular.showcase.modules.catalog.api;

import dev.modular.showcase.shared.kernel.DomainEvent;

import java.time.Instant;

public record ProductAdded(ProductId productId, String name, Instant occurredAt) implements DomainEvent {
}
