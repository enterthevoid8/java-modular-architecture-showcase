package dev.modular.showcase.modules.catalog.api;

import dev.modular.showcase.shared.kernel.Money;

public record ProductSnapshot(ProductId id, String name, Money unitPrice, int availableStock) {
}
