package dev.modular.showcase.modules.customers.api;

import java.util.List;
import java.util.Optional;

public interface CustomerManagement extends CustomerDirectory {
    CustomerSnapshot register(String name, String email);

    Optional<CustomerSnapshot> find(CustomerId customerId);

    List<CustomerSnapshot> list();
}
