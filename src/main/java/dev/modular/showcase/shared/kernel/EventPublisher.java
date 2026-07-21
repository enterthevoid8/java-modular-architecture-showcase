package dev.modular.showcase.shared.kernel;

public interface EventPublisher {
    void publish(DomainEvent event);
}
