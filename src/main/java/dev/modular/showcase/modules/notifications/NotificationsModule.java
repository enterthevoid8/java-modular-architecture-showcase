package dev.modular.showcase.modules.notifications;

import dev.modular.showcase.modules.customers.api.CustomerRegistered;
import dev.modular.showcase.modules.notifications.api.NotificationQueries;
import dev.modular.showcase.modules.notifications.internal.application.NotificationService;
import dev.modular.showcase.modules.notifications.internal.infrastructure.InMemoryNotificationRepository;
import dev.modular.showcase.modules.ordering.api.OrderPlaced;
import dev.modular.showcase.shared.kernel.EventBus;

public final class NotificationsModule {
    private NotificationsModule() {
    }

    public static NotificationQueries attach(EventBus eventBus) {
        NotificationService service = new NotificationService(new InMemoryNotificationRepository());
        eventBus.subscribe(CustomerRegistered.class, service::onCustomerRegistered);
        eventBus.subscribe(OrderPlaced.class, service::onOrderPlaced);
        return service;
    }
}
