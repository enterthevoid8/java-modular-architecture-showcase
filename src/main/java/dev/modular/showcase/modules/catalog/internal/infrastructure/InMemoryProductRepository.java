package dev.modular.showcase.modules.catalog.internal.infrastructure;

import dev.modular.showcase.modules.catalog.api.ProductId;
import dev.modular.showcase.modules.catalog.internal.domain.Product;
import dev.modular.showcase.modules.catalog.internal.domain.ProductRepository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class InMemoryProductRepository implements ProductRepository {
    private final Map<ProductId, Product> products = new LinkedHashMap<>();

    @Override
    public synchronized void save(Product product) {
        products.put(product.id(), product);
    }

    @Override
    public synchronized Optional<Product> findById(ProductId id) {
        return Optional.ofNullable(products.get(id));
    }

    @Override
    public synchronized List<Product> findAll() {
        return new ArrayList<>(products.values());
    }
}
