package dev.modular.showcase.modules.customers.api;

import java.time.Instant;

public record CustomerSnapshot(CustomerId id, String name, String email, Instant registeredAt) {
}
