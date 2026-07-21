package dev.modular.showcase.modules.notifications.internal.domain;

import java.util.List;

public interface NotificationRepository {
    void save(Notification notification);

    List<Notification> findAll();
}
