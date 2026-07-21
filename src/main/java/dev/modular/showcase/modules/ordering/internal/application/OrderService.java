package dev.modular.showcase.modules.ordering.internal.application;

import dev.modular.showcase.modules.catalog.api.Inventory;
import dev.modular.showcase.modules.catalog.api.StockReservation;
import dev.modular.showcase.modules.customers.api.CustomerDirectory;
import dev.modular.showcase.modules.ordering.api.OrderId;
import dev.modular.showcase.modules.ordering.api.OrderItemRequest;
import dev.modular.showcase.modules.ordering.api.OrderPlaced;
import dev.modular.showcase.modules.ordering.api.OrderSnapshot;
import dev.modular.showcase.modules.ordering.api.Ordering;
import dev.modular.showcase.modules.ordering.api.PlaceOrderCommand;
import dev.modular.showcase.modules.ordering.internal.domain.Order;
import dev.modular.showcase.modules.ordering.internal.domain.OrderLine;
import dev.modular.showcase.modules.ordering.internal.domain.OrderRepository;
import dev.modular.showcase.shared.error.NotFoundException;
import dev.modular.showcase.shared.kernel.EventPublisher;
import dev.modular.showcase.shared.kernel.IdGenerator;
import dev.modular.showcase.shared.kernel.TimeProvider;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public final class OrderService implements Ordering {
    private final OrderRepository repository;
    private final CustomerDirectory customers;
    private final Inventory inventory;
    private final EventPublisher events;
    private final IdGenerator ids;
    private final TimeProvider time;

    public OrderService(
            OrderRepository repository,
            CustomerDirectory customers,
            Inventory inventory,
            EventPublisher events,
            IdGenerator ids,
            TimeProvider time
    ) {
        this.repository = repository;
        this.customers = customers;
        this.inventory = inventory;
        this.events = events;
        this.ids = ids;
        this.time = time;
    }

    @Override
    public OrderSnapshot place(PlaceOrderCommand command) {
        if (!customers.exists(command.customerId())) {
            throw new NotFoundException("Unknown customer: " + command.customerId());
        }

        List<StockReservation> reservations = new ArrayList<>();
        Order order;
        Instant placedAt = time.now();
        try {
            for (OrderItemRequest item : command.items()) {
                reservations.add(inventory.reserve(item.productId(), item.quantity()));
            }
            order = new Order(
                    new OrderId(ids.nextId("order")),
                    command.customerId(),
                    reservations.stream().map(OrderLine::new).toList(),
                    placedAt
            );
        } catch (RuntimeException failure) {
            reservations.forEach(reservation -> inventory.release(reservation.productId(), reservation.quantity()));
            throw failure;
        }

        repository.save(order);
        events.publish(new OrderPlaced(order.id(), command.customerId(), order.total(), placedAt));
        return order.snapshot();
    }

    @Override
    public Optional<OrderSnapshot> find(OrderId orderId) {
        return repository.findById(orderId).map(Order::snapshot);
    }

    @Override
    public List<OrderSnapshot> list() {
        return repository.findAll().stream()
                .map(Order::snapshot)
                .sorted(Comparator.comparing(OrderSnapshot::placedAt).thenComparing(snapshot -> snapshot.id().value()))
                .toList();
    }
}
