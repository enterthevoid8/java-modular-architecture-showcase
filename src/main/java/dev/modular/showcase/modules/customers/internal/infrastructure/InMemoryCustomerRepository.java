package dev.modular.showcase.modules.customers.internal.infrastructure;

import dev.modular.showcase.modules.customers.api.CustomerId;
import dev.modular.showcase.modules.customers.internal.domain.Customer;
import dev.modular.showcase.modules.customers.internal.domain.CustomerRepository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public final class InMemoryCustomerRepository implements CustomerRepository {
    private final Map<CustomerId, Customer> customers = new LinkedHashMap<>();

    @Override
    public synchronized void save(Customer customer) {
        customers.put(customer.id(), customer);
    }

    @Override
    public synchronized Optional<Customer> findById(CustomerId id) {
        return Optional.ofNullable(customers.get(id));
    }

    @Override
    public synchronized Optional<Customer> findByEmail(String email) {
        String normalized = email.toLowerCase(Locale.ROOT);
        return customers.values().stream().filter(customer -> customer.email().equals(normalized)).findFirst();
    }

    @Override
    public synchronized List<Customer> findAll() {
        return new ArrayList<>(customers.values());
    }
}
