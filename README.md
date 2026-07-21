# Modular Architecture Showcase

A dependency-free Java 17+ reference repository demonstrating how to build a scalable modular monolith with **feature-based folders**, **explicit public APIs**, **low coupling**, **high cohesion**, and a deliberately small shared kernel.

The sample is a marketplace with four independently organized features:

- **Customers** — registration and lookup
- **Catalog** — products, prices, and inventory
- **Ordering** — order placement and stock coordination
- **Notifications** — event-driven reactions to other modules

Each feature owns its domain, application logic, infrastructure adapter, tests, and public contract. Features never reach into another feature's `internal` packages.

## Run

```bash
./scripts/run.sh demo
./scripts/run.sh shell
./scripts/test.sh
```

Windows PowerShell:

```powershell
./scripts/run.ps1 demo
./scripts/run.ps1 shell
./scripts/test.ps1
```

No Maven, Gradle, framework, database, or network access is required. Only a JDK is needed.

## Feature-based structure

```text
src/main/java/dev/modular/showcase/
├── bootstrap/                  # composition root; wires modules together
├── presentation/              # UI adapters using module APIs only
├── modules/
│   ├── customers/
│   │   ├── api/                # stable public contract
│   │   ├── internal/
│   │   │   ├── domain/         # cohesive business rules
│   │   │   ├── application/    # feature use cases
│   │   │   └── infrastructure/ # feature-owned adapters
│   │   └── CustomersModule.java
│   ├── catalog/
│   ├── ordering/
│   └── notifications/
├── platform/                   # technical implementations shared at runtime
└── shared/                     # tiny, stable shared kernel and utilities
```

This is **package by feature**, not a global `controllers/services/repositories` layout. A developer changing inventory normally works inside `modules/catalog`, rather than jumping through unrelated top-level technical folders.

## Module collaboration

```mermaid
graph LR
    UI[Console presentation] --> CAPI[Customers API]
    UI --> PAPI[Catalog API]
    UI --> OAPI[Ordering API]
    UI --> NAPI[Notifications API]

    O[Ordering internal] --> CAPI
    O --> PAPI

    C[Customers internal] --> BUS[Shared EventBus contract]
    P[Catalog internal] --> BUS
    O --> BUS
    BUS --> N[Notifications internal]

    BOOT[Bootstrap] --> C
    BOOT --> P
    BOOT --> O
    BOOT --> N
    BOOT --> EVENTIMPL[Synchronous event bus]
```

### Allowed dependencies

- A module may use its own `api` and `internal` packages.
- A module may use another module's `api` package.
- A module must not import another module's `internal` package.
- Presentation code may use module APIs, never feature internals.
- Shared code must not know about business features.
- Bootstrap is the only place allowed to compose concrete modules.

These rules are executable in `ModuleBoundaryTest`.

## Public contracts instead of implementation coupling

Ordering does not know `CustomerService` or `ProductRepository`. It depends on two narrow public contracts:

```java
public interface CustomerDirectory {
    boolean exists(CustomerId customerId);
}

public interface Inventory {
    StockReservation reserve(ProductId productId, int quantity);
    void release(ProductId productId, int quantity);
}
```

This gives each dependency a clear reason to exist and avoids coupling Ordering to unrelated customer or catalog capabilities.

## Shared code: useful, but intentionally small

The `shared` folder contains only concepts that are genuinely stable and reused across features:

- `Money`
- event publishing contracts
- clock and ID generation contracts
- validation primitives
- command tokenization
- common business exception categories

It does **not** contain feature entities, repositories, catch-all helpers, or a universal service base class. See [Shared Kernel Guidelines](docs/shared-kernel.md).

## Why this scales

1. **Discoverability:** code is grouped by business capability.
2. **Change locality:** feature changes stay within one module.
3. **Independent testing:** each module is testable through its public contract.
4. **Replaceable internals:** consumers are insulated from repository and service details.
5. **Incremental extraction:** a feature can later become a service because its API and event contracts already form a boundary.
6. **Architecture enforcement:** dependency tests prevent accidental erosion.

## Showcase scenarios

The demo performs the following flow:

1. Register a customer.
2. Add two catalog products.
3. Place an order through the Ordering API.
4. Reserve stock through the Catalog API.
5. Publish an `OrderPlaced` event.
6. Let Notifications react without Ordering calling it directly.
7. List the resulting module state.

Ordering also demonstrates compensating behavior: if reservation of a later line fails, earlier successful reservations are released.

## Tests

Run all tests:

```bash
./scripts/test.sh
```

Run one group by class-name filter:

```bash
./scripts/test.sh architecture
./scripts/test.sh ordering
./scripts/test.sh integration
```

The suite covers shared components, each feature, cross-module integration, presentation translation, rollback behavior, events, and architecture boundaries.

## Important files

- `bootstrap/ModularApplication.java` — composition root
- `modules/ordering/internal/application/OrderService.java` — cross-module orchestration through APIs
- `modules/notifications/NotificationsModule.java` — event-driven module integration
- `architecture/ModuleBoundaryTest.java` — executable dependency rules
- `docs/adding-a-module.md` — step-by-step scaling guide
- `docs/trade-offs.md` — practical limitations and alternatives

## Architectural principles illustrated

| Goal | Implementation in this repository |
|---|---|
| Feature-based folders | Each business capability owns a complete vertical slice |
| Modular reuse | Stable APIs and shared value objects are reusable without exposing internals |
| Shared utilities | Small `shared` and `platform` areas with explicit responsibilities |
| Low coupling | Cross-module imports target only public API packages |
| High cohesion | Rules, use cases, and adapters for one capability live together |
| Scalability | Modules can grow internally or be extracted behind existing contracts |
| Testability | In-memory adapters, deterministic clocks, narrow interfaces, no framework boot |
| Maintainability | Executable architecture tests guard structural decisions |

## Next steps and exercises

Try the guided extensions in [Adding a Module](docs/adding-a-module.md), such as Promotions, Shipping, Payments, or Reporting. The exercises are designed to preserve module boundaries rather than add shortcuts.
