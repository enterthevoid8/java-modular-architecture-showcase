# Architecture Walkthrough

## Modular monolith

This project is deployed as one process but designed as cooperating business modules. It keeps the operational simplicity of a monolith while applying boundaries commonly associated with distributed systems.

A modular monolith is not merely a large application with folders. The important properties are:

- explicit ownership of data and behavior;
- a narrow public surface per module;
- no direct access to another module's internals;
- collaboration through commands, queries, and events;
- a composition root that makes dependencies visible.

## Vertical slices inside each feature

Every substantial feature uses the same local pattern:

```text
feature/
├── api/             externally visible commands, queries, DTOs, IDs, events
├── internal/
│   ├── domain/      entities, value objects, invariants, repository abstractions
│   ├── application/ use-case coordination
│   └── infrastructure/ concrete adapters owned by the feature
└── FeatureModule    construction boundary
```

The local layers are implementation details of the feature. They are not global buckets shared by the whole application.

## Synchronous collaboration

Ordering synchronously needs two answers before it can accept an order:

1. Does the customer exist?
2. Can the requested stock be reserved?

It therefore uses `CustomerDirectory` and `Inventory`, both in public API packages. The contracts are narrower than the full management APIs.

```mermaid
sequenceDiagram
    participant UI as Console
    participant O as Ordering API
    participant C as CustomerDirectory API
    participant I as Inventory API
    participant E as EventBus
    participant N as Notifications

    UI->>O: place(command)
    O->>C: exists(customerId)
    C-->>O: true
    loop each line
        O->>I: reserve(productId, quantity)
        I-->>O: reservation
    end
    O->>E: publish(OrderPlaced)
    E->>N: onOrderPlaced(event)
    O-->>UI: OrderSnapshot
```

## Asynchronous-style collaboration

Notifications should not be part of the ordering transaction's core orchestration. Ordering publishes a public event and knows nothing about subscribers. The showcase event bus is synchronous for determinism, but the contract can later be implemented by a durable broker adapter.

Use an event when:

- the producer should not know every reaction;
- consumers can be added independently;
- temporary or eventual consistency is acceptable;
- the event represents a completed business fact.

Use a direct API call when the producer needs a response to complete its own decision.

## Composition root

`ModularApplication` is the one place where concrete feature modules and platform adapters are assembled. It shows the complete runtime dependency graph in code.

Feature internals do not instantiate other modules, event buses, clocks, or ID generators. Those dependencies are supplied from the outside.

## Data ownership

Each feature owns its repository abstraction and implementation. There is no application-wide generic repository. This prevents a generic data layer from becoming the real coupling point between unrelated features.

Even in one database, module ownership should remain clear. Cross-module reads should use APIs, read models, replicated projections, or published events rather than joining another feature's private tables from arbitrary code.
