package dev.modular.showcase.modules.notifications.internal.domain;

import dev.modular.showcase.modules.notifications.api.NotificationView;
import dev.modular.showcase.shared.validation.Preconditions;

import java.time.Instant;
import java.util.Objects;

public record Notification(String recipient, String subject, String body, Instant createdAt) {
    public Notification {
        recipient = Preconditions.nonBlank(recipient, "recipient");
        subject = Preconditions.nonBlank(subject, "subject");
        body = Preconditions.nonBlank(body, "body");
        Objects.requireNonNull(createdAt, "createdAt");
    }

    public NotificationView view() {
        return new NotificationView(recipient, subject, body, createdAt);
    }
}
