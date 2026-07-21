package dev.modular.showcase.modules.notifications.api;

import java.time.Instant;

public record NotificationView(String recipient, String subject, String body, Instant createdAt) {
}
