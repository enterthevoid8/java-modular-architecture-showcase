package dev.modular.showcase.modules.catalog.internal.domain;

import dev.modular.showcase.modules.catalog.api.ProductId;
import dev.modular.showcase.modules.catalog.api.ProductSnapshot;
import dev.modular.showcase.modules.catalog.api.StockReservation;
import dev.modular.showcase.shared.error.ConflictException;
import dev.modular.showcase.shared.kernel.Money;
import dev.modular.showcase.shared.validation.Preconditions;

import java.util.Objects;

public final class Product {
    private final ProductId id;
    private final String name;
    private final Money unitPrice;
    private int stock;

    public Product(ProductId id, String name, Money unitPrice, int stock) {
        this.id = Objects.requireNonNull(id, "id");
        this.name = Preconditions.nonBlank(name, "name");
        this.unitPrice = Objects.requireNonNull(unitPrice, "unitPrice");
        this.stock = Preconditions.nonNegative(stock, "stock");
    }

    public ProductId id() {
        return id;
    }

    public synchronized StockReservation reserve(int quantity) {
        Preconditions.positive(quantity, "quantity");
        if (quantity > stock) {
            throw new ConflictException("Insufficient stock for " + id + ": requested " + quantity + ", available " + stock);
        }
        stock -= quantity;
        return new StockReservation(id, name, quantity, unitPrice);
    }

    public synchronized void restock(int quantity) {
        stock += Preconditions.positive(quantity, "quantity");
    }

    public synchronized ProductSnapshot snapshot() {
        return new ProductSnapshot(id, name, unitPrice, stock);
    }
}
