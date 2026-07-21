package dev.modular.showcase.modules.ordering.api;

import dev.modular.showcase.modules.catalog.api.ProductId;
import dev.modular.showcase.shared.kernel.Money;

public record OrderLineView(ProductId productId, String productName, int quantity, Money unitPrice, Money lineTotal) {
}
