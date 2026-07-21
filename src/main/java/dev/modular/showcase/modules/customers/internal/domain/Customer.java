package dev.modular.showcase.modules.customers.internal.domain;

import dev.modular.showcase.modules.customers.api.CustomerId;
import dev.modular.showcase.modules.customers.api.CustomerSnapshot;
import dev.modular.showcase.shared.validation.Preconditions;

import java.time.Instant;
import java.util.Locale;
import java.util.Objects;

public final class Customer {
    private final CustomerId id;
    private final String name;
    private final String email;
    private final Instant registeredAt;

    public Customer(CustomerId id, String name, String email, Instant registeredAt) {
        this.id = Objects.requireNonNull(id, "id");
        this.name = Preconditions.nonBlank(name, "name");
        this.email = normalizeEmail(email);
        this.registeredAt = Objects.requireNonNull(registeredAt, "registeredAt");
    }

    private static String normalizeEmail(String email) {
        String normalized = Preconditions.nonBlank(email, "email").toLowerCase(Locale.ROOT);
        if (!normalized.contains("@") || normalized.startsWith("@") || normalized.endsWith("@")) {
            throw new IllegalArgumentException("email must contain a local part and domain");
        }
        return normalized;
    }

    public CustomerId id() {
        return id;
    }

    public String email() {
        return email;
    }

    public CustomerSnapshot snapshot() {
        return new CustomerSnapshot(id, name, email, registeredAt);
    }
}
