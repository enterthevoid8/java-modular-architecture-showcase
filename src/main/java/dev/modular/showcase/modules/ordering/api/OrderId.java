package dev.modular.showcase.modules.ordering.api;

import dev.modular.showcase.shared.validation.Preconditions;

public record OrderId(String value) {
    public OrderId {
        value = Preconditions.nonBlank(value, "orderId");
    }

    @Override
    public String toString() {
        return value;
    }
}
