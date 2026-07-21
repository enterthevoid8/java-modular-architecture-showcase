package dev.modular.showcase.modules.ordering.api;

import dev.modular.showcase.modules.catalog.api.ProductId;
import dev.modular.showcase.shared.validation.Preconditions;

import java.util.Objects;

public record OrderItemRequest(ProductId productId, int quantity) {
    public OrderItemRequest {
        Objects.requireNonNull(productId, "productId");
        quantity = Preconditions.positive(quantity, "quantity");
    }
}
