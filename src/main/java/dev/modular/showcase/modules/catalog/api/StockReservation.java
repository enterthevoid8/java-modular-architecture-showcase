package dev.modular.showcase.modules.catalog.api;

import dev.modular.showcase.shared.kernel.Money;

public record StockReservation(ProductId productId, String productName, int quantity, Money unitPrice) {
    public Money lineTotal() {
        return unitPrice.multiply(quantity);
    }
}
