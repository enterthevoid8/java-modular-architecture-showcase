package dev.modular.showcase.modules.notifications.internal.infrastructure;

import dev.modular.showcase.modules.notifications.internal.domain.Notification;
import dev.modular.showcase.modules.notifications.internal.domain.NotificationRepository;

import java.util.ArrayList;
import java.util.List;

public final class InMemoryNotificationRepository implements NotificationRepository {
    private final List<Notification> notifications = new ArrayList<>();

    @Override
    public synchronized void save(Notification notification) {
        notifications.add(notification);
    }

    @Override
    public synchronized List<Notification> findAll() {
        return new ArrayList<>(notifications);
    }
}
