package dev.modular.showcase.modules.catalog.internal.application;

import dev.modular.showcase.modules.catalog.api.CatalogManagement;
import dev.modular.showcase.modules.catalog.api.ProductAdded;
import dev.modular.showcase.modules.catalog.api.ProductId;
import dev.modular.showcase.modules.catalog.api.ProductSnapshot;
import dev.modular.showcase.modules.catalog.api.StockReservation;
import dev.modular.showcase.modules.catalog.internal.domain.Product;
import dev.modular.showcase.modules.catalog.internal.domain.ProductRepository;
import dev.modular.showcase.shared.error.NotFoundException;
import dev.modular.showcase.shared.kernel.EventPublisher;
import dev.modular.showcase.shared.kernel.IdGenerator;
import dev.modular.showcase.shared.kernel.Money;
import dev.modular.showcase.shared.kernel.TimeProvider;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public final class CatalogService implements CatalogManagement {
    private final ProductRepository repository;
    private final EventPublisher events;
    private final IdGenerator ids;
    private final TimeProvider time;

    public CatalogService(ProductRepository repository, EventPublisher events, IdGenerator ids, TimeProvider time) {
        this.repository = repository;
        this.events = events;
        this.ids = ids;
        this.time = time;
    }

    @Override
    public ProductSnapshot addProduct(String name, Money unitPrice, int initialStock) {
        Product product = new Product(new ProductId(ids.nextId("product")), name, unitPrice, initialStock);
        repository.save(product);
        events.publish(new ProductAdded(product.id(), product.snapshot().name(), time.now()));
        return product.snapshot();
    }

    @Override
    public StockReservation reserve(ProductId productId, int quantity) {
        Product product = requireProduct(productId);
        StockReservation reservation = product.reserve(quantity);
        repository.save(product);
        return reservation;
    }

    @Override
    public void release(ProductId productId, int quantity) {
        Product product = requireProduct(productId);
        product.restock(quantity);
        repository.save(product);
    }

    @Override
    public void restock(ProductId productId, int quantity) {
        release(productId, quantity);
    }

    @Override
    public Optional<ProductSnapshot> find(ProductId productId) {
        return repository.findById(productId).map(Product::snapshot);
    }

    @Override
    public List<ProductSnapshot> list() {
        return repository.findAll().stream()
                .map(Product::snapshot)
                .sorted(Comparator.comparing(snapshot -> snapshot.id().value()))
                .toList();
    }

    private Product requireProduct(ProductId productId) {
        return repository.findById(productId)
                .orElseThrow(() -> new NotFoundException("Unknown product: " + productId));
    }
}
