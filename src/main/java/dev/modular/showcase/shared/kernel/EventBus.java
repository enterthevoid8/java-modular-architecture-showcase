package dev.modular.showcase.shared.kernel;

import java.util.function.Consumer;

public interface EventBus extends EventPublisher {
    <E extends DomainEvent> void subscribe(Class<E> eventType, Consumer<E> handler);
}
