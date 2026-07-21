package dev.modular.showcase.modules.customers;

import dev.modular.showcase.modules.customers.api.CustomerManagement;
import dev.modular.showcase.modules.customers.api.CustomerRegistered;
import dev.modular.showcase.platform.events.SynchronousEventBus;
import dev.modular.showcase.platform.id.SequentialIdGenerator;
import dev.modular.showcase.platform.time.FixedTimeProvider;
import dev.modular.showcase.shared.error.ConflictException;
import dev.modular.showcase.testsupport.Assertions;
import dev.modular.showcase.testsupport.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public final class CustomersModuleTest {
    @Test
    void registersAndFindsCustomer() {
        var bus = new SynchronousEventBus();
        CustomerManagement customers = CustomersModule.inMemory(bus, new SequentialIdGenerator(), new FixedTimeProvider(Instant.parse("2026-07-17T10:00:00Z")));
        var registered = customers.register(" Ada Lovelace ", "ADA@EXAMPLE.COM");
        Assertions.assertEquals("Ada Lovelace", registered.name());
        Assertions.assertEquals("ada@example.com", registered.email());
        Assertions.assertTrue(customers.exists(registered.id()), "Registered customer should exist");
    }

    @Test
    void emitsPublicModuleEvent() {
        var bus = new SynchronousEventBus();
        List<CustomerRegistered> events = new ArrayList<>();
        bus.subscribe(CustomerRegistered.class, events::add);
        CustomerManagement customers = CustomersModule.inMemory(bus, new SequentialIdGenerator(), new FixedTimeProvider(Instant.EPOCH));
        customers.register("Grace Hopper", "grace@example.com");
        Assertions.assertEquals(1, events.size());
        Assertions.assertEquals("grace@example.com", events.get(0).email());
    }

    @Test
    void rejectsDuplicateEmail() {
        var bus = new SynchronousEventBus();
        CustomerManagement customers = CustomersModule.inMemory(bus, new SequentialIdGenerator(), new FixedTimeProvider(Instant.EPOCH));
        customers.register("One", "same@example.com");
        Assertions.assertThrows(ConflictException.class, () -> customers.register("Two", "SAME@example.com"));
    }

    @Test
    void validatesEmailInsideCustomerFeature() {
        var bus = new SynchronousEventBus();
        CustomerManagement customers = CustomersModule.inMemory(bus, new SequentialIdGenerator(), new FixedTimeProvider(Instant.EPOCH));
        Assertions.assertThrows(IllegalArgumentException.class, () -> customers.register("No Email", "invalid"));
    }
}
