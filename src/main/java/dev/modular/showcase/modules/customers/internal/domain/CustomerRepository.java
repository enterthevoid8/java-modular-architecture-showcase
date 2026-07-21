package dev.modular.showcase.modules.customers.internal.domain;

import dev.modular.showcase.modules.customers.api.CustomerId;

import java.util.List;
import java.util.Optional;

public interface CustomerRepository {
    void save(Customer customer);

    Optional<Customer> findById(CustomerId id);

    Optional<Customer> findByEmail(String email);

    List<Customer> findAll();
}
