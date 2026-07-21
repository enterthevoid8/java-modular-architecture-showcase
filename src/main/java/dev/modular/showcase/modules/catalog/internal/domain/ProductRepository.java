package dev.modular.showcase.modules.catalog.internal.domain;

import dev.modular.showcase.modules.catalog.api.ProductId;

import java.util.List;
import java.util.Optional;

public interface ProductRepository {
    void save(Product product);

    Optional<Product> findById(ProductId id);

    List<Product> findAll();
}
