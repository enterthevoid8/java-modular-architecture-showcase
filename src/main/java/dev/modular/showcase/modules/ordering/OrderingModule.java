package dev.modular.showcase.modules.ordering;

import dev.modular.showcase.modules.catalog.api.Inventory;
import dev.modular.showcase.modules.customers.api.CustomerDirectory;
import dev.modular.showcase.modules.ordering.api.Ordering;
import dev.modular.showcase.modules.ordering.internal.application.OrderService;
import dev.modular.showcase.modules.ordering.internal.infrastructure.InMemoryOrderRepository;
import dev.modular.showcase.shared.kernel.EventPublisher;
import dev.modular.showcase.shared.kernel.IdGenerator;
import dev.modular.showcase.shared.kernel.TimeProvider;

public final class OrderingModule {
    private OrderingModule() {
    }

    public static Ordering inMemory(
            CustomerDirectory customers,
            Inventory inventory,
            EventPublisher events,
            IdGenerator ids,
            TimeProvider time
    ) {
        return new OrderService(new InMemoryOrderRepository(), customers, inventory, events, ids, time);
    }
}
