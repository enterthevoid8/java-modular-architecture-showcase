package dev.modular.showcase.bootstrap;

import dev.modular.showcase.modules.catalog.CatalogModule;
import dev.modular.showcase.modules.catalog.api.CatalogManagement;
import dev.modular.showcase.modules.customers.CustomersModule;
import dev.modular.showcase.modules.customers.api.CustomerManagement;
import dev.modular.showcase.modules.notifications.NotificationsModule;
import dev.modular.showcase.modules.notifications.api.NotificationQueries;
import dev.modular.showcase.modules.ordering.OrderingModule;
import dev.modular.showcase.modules.ordering.api.Ordering;
import dev.modular.showcase.platform.events.SynchronousEventBus;
import dev.modular.showcase.platform.id.SequentialIdGenerator;
import dev.modular.showcase.platform.time.SystemTimeProvider;
import dev.modular.showcase.shared.kernel.EventBus;
import dev.modular.showcase.shared.kernel.IdGenerator;
import dev.modular.showcase.shared.kernel.TimeProvider;

public record ModularApplication(
        CustomerManagement customers,
        CatalogManagement catalog,
        Ordering orders,
        NotificationQueries notifications
) {
    public static ModularApplication inMemory() {
        return inMemory(new SystemTimeProvider());
    }

    public static ModularApplication inMemory(TimeProvider time) {
        EventBus events = new SynchronousEventBus();
        IdGenerator ids = new SequentialIdGenerator();
        NotificationQueries notifications = NotificationsModule.attach(events);
        CustomerManagement customers = CustomersModule.inMemory(events, ids, time);
        CatalogManagement catalog = CatalogModule.inMemory(events, ids, time);
        Ordering orders = OrderingModule.inMemory(customers, catalog, events, ids, time);
        return new ModularApplication(customers, catalog, orders, notifications);
    }
}
