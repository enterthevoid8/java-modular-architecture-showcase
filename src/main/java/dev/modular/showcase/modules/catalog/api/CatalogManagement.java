package dev.modular.showcase.modules.catalog.api;

import dev.modular.showcase.shared.kernel.Money;

import java.util.List;
import java.util.Optional;

public interface CatalogManagement extends Inventory {
    ProductSnapshot addProduct(String name, Money unitPrice, int initialStock);

    void restock(ProductId productId, int quantity);

    Optional<ProductSnapshot> find(ProductId productId);

    List<ProductSnapshot> list();
}
