package dev.modular.showcase.modules.catalog.api;

public interface Inventory {
    StockReservation reserve(ProductId productId, int quantity);

    void release(ProductId productId, int quantity);
}
