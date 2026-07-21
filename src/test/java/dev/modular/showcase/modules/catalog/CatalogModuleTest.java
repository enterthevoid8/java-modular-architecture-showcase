package dev.modular.showcase.modules.catalog;

import dev.modular.showcase.modules.catalog.api.CatalogManagement;
import dev.modular.showcase.platform.events.SynchronousEventBus;
import dev.modular.showcase.platform.id.SequentialIdGenerator;
import dev.modular.showcase.platform.time.FixedTimeProvider;
import dev.modular.showcase.shared.error.ConflictException;
import dev.modular.showcase.shared.error.NotFoundException;
import dev.modular.showcase.shared.kernel.Money;
import dev.modular.showcase.testsupport.Assertions;
import dev.modular.showcase.testsupport.Test;

import java.time.Instant;

public final class CatalogModuleTest {
    private CatalogManagement catalog() {
        return CatalogModule.inMemory(new SynchronousEventBus(), new SequentialIdGenerator(), new FixedTimeProvider(Instant.EPOCH));
    }

    @Test
    void addsAndListsProducts() {
        CatalogManagement catalog = catalog();
        var product = catalog.addProduct("Keyboard", Money.of("100", "USD"), 3);
        Assertions.assertEquals(1, catalog.list().size());
        Assertions.assertEquals(product, catalog.find(product.id()).orElseThrow());
    }

    @Test
    void reservesAndReleasesStock() {
        CatalogManagement catalog = catalog();
        var product = catalog.addProduct("Keyboard", Money.of("100", "USD"), 3);
        catalog.reserve(product.id(), 2);
        Assertions.assertEquals(1, catalog.find(product.id()).orElseThrow().availableStock());
        catalog.release(product.id(), 1);
        Assertions.assertEquals(2, catalog.find(product.id()).orElseThrow().availableStock());
    }

    @Test
    void rejectsReservationBeyondStock() {
        CatalogManagement catalog = catalog();
        var product = catalog.addProduct("Keyboard", Money.of("100", "USD"), 1);
        Assertions.assertThrows(ConflictException.class, () -> catalog.reserve(product.id(), 2));
    }

    @Test
    void reportsUnknownProducts() {
        CatalogManagement catalog = catalog();
        Assertions.assertThrows(NotFoundException.class, () -> catalog.reserve(new dev.modular.showcase.modules.catalog.api.ProductId("missing"), 1));
    }
}
