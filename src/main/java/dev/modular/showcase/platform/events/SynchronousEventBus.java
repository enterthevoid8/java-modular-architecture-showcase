package dev.modular.showcase.platform.events;

import dev.modular.showcase.shared.kernel.DomainEvent;
import dev.modular.showcase.shared.kernel.EventBus;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

public final class SynchronousEventBus implements EventBus {
    private final Map<Class<?>, List<Consumer<DomainEvent>>> handlers = new LinkedHashMap<>();

    @Override
    public synchronized <E extends DomainEvent> void subscribe(Class<E> eventType, Consumer<E> handler) {
        Objects.requireNonNull(eventType, "eventType");
        Objects.requireNonNull(handler, "handler");
        Consumer<DomainEvent> adapted = event -> handler.accept(eventType.cast(event));
        handlers.computeIfAbsent(eventType, ignored -> new ArrayList<>()).add(adapted);
    }

    @Override
    public void publish(DomainEvent event) {
        Objects.requireNonNull(event, "event");
        List<Consumer<DomainEvent>> subscribers;
        synchronized (this) {
            subscribers = List.copyOf(handlers.getOrDefault(event.getClass(), List.of()));
        }
        subscribers.forEach(handler -> handler.accept(event));
    }
}
