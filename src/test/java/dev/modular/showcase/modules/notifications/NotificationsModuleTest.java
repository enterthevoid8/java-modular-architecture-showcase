package dev.modular.showcase.modules.notifications;

import dev.modular.showcase.modules.customers.CustomersModule;
import dev.modular.showcase.modules.customers.api.CustomerManagement;
import dev.modular.showcase.modules.notifications.api.NotificationQueries;
import dev.modular.showcase.platform.events.SynchronousEventBus;
import dev.modular.showcase.platform.id.SequentialIdGenerator;
import dev.modular.showcase.platform.time.FixedTimeProvider;
import dev.modular.showcase.testsupport.Assertions;
import dev.modular.showcase.testsupport.Test;

import java.time.Instant;

public final class NotificationsModuleTest {
    @Test
    void reactsToPublicEventsWithoutCallingCustomerInternals() {
        var bus = new SynchronousEventBus();
        NotificationQueries notifications = NotificationsModule.attach(bus);
        CustomerManagement customers = CustomersModule.inMemory(bus, new SequentialIdGenerator(), new FixedTimeProvider(Instant.EPOCH));
        customers.register("Ada", "ada@example.com");
        Assertions.assertEquals(1, notifications.list().size());
        Assertions.assertEquals("ada@example.com", notifications.list().get(0).recipient());
    }
}
