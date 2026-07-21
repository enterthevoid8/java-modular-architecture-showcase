package dev.modular.showcase.modules.catalog;

import dev.modular.showcase.modules.catalog.api.CatalogManagement;
import dev.modular.showcase.modules.catalog.internal.application.CatalogService;
import dev.modular.showcase.modules.catalog.internal.infrastructure.InMemoryProductRepository;
import dev.modular.showcase.shared.kernel.EventPublisher;
import dev.modular.showcase.shared.kernel.IdGenerator;
import dev.modular.showcase.shared.kernel.TimeProvider;

public final class CatalogModule {
    private CatalogModule() {
    }

    public static CatalogManagement inMemory(EventPublisher events, IdGenerator ids, TimeProvider time) {
        return new CatalogService(new InMemoryProductRepository(), events, ids, time);
    }
}
