package dev.modular.showcase.modules.customers.api;

import dev.modular.showcase.shared.validation.Preconditions;

public record CustomerId(String value) {
    public CustomerId {
        value = Preconditions.nonBlank(value, "customerId");
    }

    @Override
    public String toString() {
        return value;
    }
}
