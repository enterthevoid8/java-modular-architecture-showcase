package dev.modular.showcase.modules.notifications.internal.application;

import dev.modular.showcase.modules.customers.api.CustomerRegistered;
import dev.modular.showcase.modules.notifications.api.NotificationQueries;
import dev.modular.showcase.modules.notifications.api.NotificationView;
import dev.modular.showcase.modules.notifications.internal.domain.Notification;
import dev.modular.showcase.modules.notifications.internal.domain.NotificationRepository;
import dev.modular.showcase.modules.ordering.api.OrderPlaced;

import java.util.List;

public final class NotificationService implements NotificationQueries {
    private final NotificationRepository repository;

    public NotificationService(NotificationRepository repository) {
        this.repository = repository;
    }

    public void onCustomerRegistered(CustomerRegistered event) {
        repository.save(new Notification(
                event.email(),
                "Welcome",
                "Customer " + event.customerId() + " was registered successfully.",
                event.occurredAt()
        ));
    }

    public void onOrderPlaced(OrderPlaced event) {
        repository.save(new Notification(
                event.customerId().toString(),
                "Order placed",
                "Order " + event.orderId() + " was accepted for " + event.total() + ".",
                event.occurredAt()
        ));
    }

    @Override
    public List<NotificationView> list() {
        return repository.findAll().stream().map(Notification::view).toList();
    }
}
