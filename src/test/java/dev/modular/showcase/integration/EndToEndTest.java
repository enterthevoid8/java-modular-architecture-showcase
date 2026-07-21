package dev.modular.showcase.integration;

import dev.modular.showcase.bootstrap.ModularApplication;
import dev.modular.showcase.modules.ordering.api.OrderItemRequest;
import dev.modular.showcase.modules.ordering.api.PlaceOrderCommand;
import dev.modular.showcase.platform.time.FixedTimeProvider;
import dev.modular.showcase.shared.kernel.Money;
import dev.modular.showcase.testsupport.Assertions;
import dev.modular.showcase.testsupport.Test;

import java.time.Instant;
import java.util.List;

public final class EndToEndTest {
    @Test
    void modulesCollaborateThroughContractsAndEvents() {
        var app = ModularApplication.inMemory(new FixedTimeProvider(Instant.parse("2026-07-17T12:00:00Z")));
        var customer = app.customers().register("Ada", "ada@example.com");
        var keyboard = app.catalog().addProduct("Keyboard", Money.of("80", "USD"), 10);
        var dock = app.catalog().addProduct("Dock", Money.of("120", "USD"), 5);
        var order = app.orders().place(new PlaceOrderCommand(customer.id(), List.of(
                new OrderItemRequest(keyboard.id(), 2),
                new OrderItemRequest(dock.id(), 1)
        )));
        Assertions.assertEquals(Money.of("280", "USD"), order.total());
        Assertions.assertEquals(2, app.notifications().list().size());
        Assertions.assertEquals(8, app.catalog().find(keyboard.id()).orElseThrow().availableStock());
    }
}
