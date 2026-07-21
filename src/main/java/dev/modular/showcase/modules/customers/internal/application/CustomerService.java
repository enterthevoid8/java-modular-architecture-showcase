package dev.modular.showcase.modules.customers.internal.application;

import dev.modular.showcase.modules.customers.api.CustomerId;
import dev.modular.showcase.modules.customers.api.CustomerManagement;
import dev.modular.showcase.modules.customers.api.CustomerRegistered;
import dev.modular.showcase.modules.customers.api.CustomerSnapshot;
import dev.modular.showcase.modules.customers.internal.domain.Customer;
import dev.modular.showcase.modules.customers.internal.domain.CustomerRepository;
import dev.modular.showcase.shared.error.ConflictException;
import dev.modular.showcase.shared.kernel.EventPublisher;
import dev.modular.showcase.shared.kernel.IdGenerator;
import dev.modular.showcase.shared.kernel.TimeProvider;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public final class CustomerService implements CustomerManagement {
    private final CustomerRepository repository;
    private final EventPublisher events;
    private final IdGenerator ids;
    private final TimeProvider time;

    public CustomerService(CustomerRepository repository, EventPublisher events, IdGenerator ids, TimeProvider time) {
        this.repository = repository;
        this.events = events;
        this.ids = ids;
        this.time = time;
    }

    @Override
    public CustomerSnapshot register(String name, String email) {
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        repository.findByEmail(normalizedEmail).ifPresent(existing -> {
            throw new ConflictException("Customer email already registered: " + normalizedEmail);
        });
        Instant registeredAt = time.now();
        Customer customer = new Customer(new CustomerId(ids.nextId("customer")), name, normalizedEmail, registeredAt);
        repository.save(customer);
        events.publish(new CustomerRegistered(customer.id(), customer.email(), registeredAt));
        return customer.snapshot();
    }

    @Override
    public Optional<CustomerSnapshot> find(CustomerId customerId) {
        return repository.findById(customerId).map(Customer::snapshot);
    }

    @Override
    public boolean exists(CustomerId customerId) {
        return repository.findById(customerId).isPresent();
    }

    @Override
    public List<CustomerSnapshot> list() {
        return repository.findAll().stream()
                .map(Customer::snapshot)
                .sorted(Comparator.comparing(CustomerSnapshot::registeredAt).thenComparing(snapshot -> snapshot.id().value()))
                .toList();
    }
}
