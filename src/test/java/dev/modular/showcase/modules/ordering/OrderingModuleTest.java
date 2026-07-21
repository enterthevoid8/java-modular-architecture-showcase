package dev.modular.showcase.modules.ordering;

import dev.modular.showcase.modules.catalog.CatalogModule;
import dev.modular.showcase.modules.catalog.api.CatalogManagement;
import dev.modular.showcase.modules.customers.CustomersModule;
import dev.modular.showcase.modules.customers.api.CustomerManagement;
import dev.modular.showcase.modules.ordering.api.OrderItemRequest;
import dev.modular.showcase.modules.ordering.api.OrderPlaced;
import dev.modular.showcase.modules.ordering.api.Ordering;
import dev.modular.showcase.modules.ordering.api.PlaceOrderCommand;
import dev.modular.showcase.platform.events.SynchronousEventBus;
import dev.modular.showcase.platform.id.SequentialIdGenerator;
import dev.modular.showcase.platform.time.FixedTimeProvider;
import dev.modular.showcase.shared.error.ConflictException;
import dev.modular.showcase.shared.error.NotFoundException;
import dev.modular.showcase.shared.kernel.Money;
import dev.modular.showcase.testsupport.Assertions;
import dev.modular.showcase.testsupport.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public final class OrderingModuleTest {
    @Test
    void placesOrderThroughPublicModuleContracts() {
        var bus = new SynchronousEventBus();
        var ids = new SequentialIdGenerator();
        var time = new FixedTimeProvider(Instant.parse("2026-07-17T10:00:00Z"));
        CustomerManagement customers = CustomersModule.inMemory(bus, ids, time);
        CatalogManagement catalog = CatalogModule.inMemory(bus, ids, time);
        Ordering orders = OrderingModule.inMemory(customers, catalog, bus, ids, time);
        var customer = customers.register("Ada", "ada@example.com");
        var product = catalog.addProduct("Keyboard", Money.of("25", "USD"), 5);
        var order = orders.place(new PlaceOrderCommand(customer.id(), List.of(new OrderItemRequest(product.id(), 2))));
        Assertions.assertEquals(Money.of("50", "USD"), order.total());
        Assertions.assertEquals(3, catalog.find(product.id()).orElseThrow().availableStock());
    }

    @Test
    void publishesOrderPlacedEvent() {
        var bus = new SynchronousEventBus();
        var ids = new SequentialIdGenerator();
        var time = new FixedTimeProvider(Instant.EPOCH);
        List<OrderPlaced> events = new ArrayList<>();
        bus.subscribe(OrderPlaced.class, events::add);
        CustomerManagement customers = CustomersModule.inMemory(bus, ids, time);
        CatalogManagement catalog = CatalogModule.inMemory(bus, ids, time);
        Ordering orders = OrderingModule.inMemory(customers, catalog, bus, ids, time);
        var customer = customers.register("Ada", "ada@example.com");
        var product = catalog.addProduct("Keyboard", Money.of("25", "USD"), 5);
        orders.place(new PlaceOrderCommand(customer.id(), List.of(new OrderItemRequest(product.id(), 1))));
        Assertions.assertEquals(1, events.size());
    }

    @Test
    void rejectsUnknownCustomerBeforeReservingStock() {
        var bus = new SynchronousEventBus();
        var ids = new SequentialIdGenerator();
        var time = new FixedTimeProvider(Instant.EPOCH);
        CustomerManagement customers = CustomersModule.inMemory(bus, ids, time);
        CatalogManagement catalog = CatalogModule.inMemory(bus, ids, time);
        Ordering orders = OrderingModule.inMemory(customers, catalog, bus, ids, time);
        var product = catalog.addProduct("Keyboard", Money.of("25", "USD"), 5);
        Assertions.assertThrows(NotFoundException.class, () -> orders.place(new PlaceOrderCommand(
                new dev.modular.showcase.modules.customers.api.CustomerId("missing"),
                List.of(new OrderItemRequest(product.id(), 1))
        )));
        Assertions.assertEquals(5, catalog.find(product.id()).orElseThrow().availableStock());
    }

    @Test
    void rollsBackEarlierReservationsWhenLaterItemFails() {
        var bus = new SynchronousEventBus();
        var ids = new SequentialIdGenerator();
        var time = new FixedTimeProvider(Instant.EPOCH);
        CustomerManagement customers = CustomersModule.inMemory(bus, ids, time);
        CatalogManagement catalog = CatalogModule.inMemory(bus, ids, time);
        Ordering orders = OrderingModule.inMemory(customers, catalog, bus, ids, time);
        var customer = customers.register("Ada", "ada@example.com");
        var first = catalog.addProduct("Keyboard", Money.of("25", "USD"), 5);
        var second = catalog.addProduct("Dock", Money.of("50", "USD"), 1);
        Assertions.assertThrows(ConflictException.class, () -> orders.place(new PlaceOrderCommand(customer.id(), List.of(
                new OrderItemRequest(first.id(), 2),
                new OrderItemRequest(second.id(), 2)
        ))));
        Assertions.assertEquals(5, catalog.find(first.id()).orElseThrow().availableStock());
        Assertions.assertEquals(1, catalog.find(second.id()).orElseThrow().availableStock());
    }

    @Test
    void rejectsMixedCurrenciesAtDomainBoundary() {
        var bus = new SynchronousEventBus();
        var ids = new SequentialIdGenerator();
        var time = new FixedTimeProvider(Instant.EPOCH);
        CustomerManagement customers = CustomersModule.inMemory(bus, ids, time);
        CatalogManagement catalog = CatalogModule.inMemory(bus, ids, time);
        Ordering orders = OrderingModule.inMemory(customers, catalog, bus, ids, time);
        var customer = customers.register("Ada", "ada@example.com");
        var usd = catalog.addProduct("Keyboard", Money.of("25", "USD"), 5);
        var eur = catalog.addProduct("Dock", Money.of("50", "EUR"), 5);
        Assertions.assertThrows(IllegalArgumentException.class, () -> orders.place(new PlaceOrderCommand(customer.id(), List.of(
                new OrderItemRequest(usd.id(), 1), new OrderItemRequest(eur.id(), 1)
        ))));
        Assertions.assertEquals(5, catalog.find(usd.id()).orElseThrow().availableStock());
        Assertions.assertEquals(5, catalog.find(eur.id()).orElseThrow().availableStock());
    }
}
