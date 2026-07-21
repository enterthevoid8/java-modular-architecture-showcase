package dev.modular.showcase.modules.customers;

import dev.modular.showcase.modules.customers.api.CustomerManagement;
import dev.modular.showcase.modules.customers.internal.application.CustomerService;
import dev.modular.showcase.modules.customers.internal.infrastructure.InMemoryCustomerRepository;
import dev.modular.showcase.shared.kernel.EventPublisher;
import dev.modular.showcase.shared.kernel.IdGenerator;
import dev.modular.showcase.shared.kernel.TimeProvider;

public final class CustomersModule {
    private CustomersModule() {
    }

    public static CustomerManagement inMemory(EventPublisher events, IdGenerator ids, TimeProvider time) {
        return new CustomerService(new InMemoryCustomerRepository(), events, ids, time);
    }
}
