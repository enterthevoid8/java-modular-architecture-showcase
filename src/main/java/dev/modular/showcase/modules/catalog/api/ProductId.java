package dev.modular.showcase.modules.catalog.api;

import dev.modular.showcase.shared.validation.Preconditions;

public record ProductId(String value) {
    public ProductId {
        value = Preconditions.nonBlank(value, "productId");
    }

    @Override
    public String toString() {
        return value;
    }
}
