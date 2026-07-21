# Module Boundaries

## Public versus internal

The `api` package is the module's promise to the rest of the system. It should be deliberately small and relatively stable. Internal packages may change freely as long as the API behavior remains compatible.

Public API candidates:

- command and query interfaces;
- immutable request and response records;
- typed identifiers used by consumers;
- integration events;
- explicitly documented error behavior.

Internal candidates:

- domain entities;
- repository interfaces and implementations;
- application services;
- ORM mappings;
- caching details;
- vendor SDKs;
- local helper classes.

## Cross-module dependency rule

A feature may import another feature only through:

```text
dev.modular.showcase.modules.<other-feature>.api
```

It may not import:

```text
dev.modular.showcase.modules.<other-feature>.internal
```

The test suite scans source imports to enforce this rule.

## Contract design

Prefer role-specific interfaces. Ordering uses `CustomerDirectory`, not all of `CustomerManagement`. This reduces the number of methods and concepts that can affect Ordering.

Avoid returning mutable domain entities across boundaries. Use immutable snapshots and requests. An internal `Customer` never leaves its module; consumers receive `CustomerSnapshot`.

## Cycles

A dependency cycle means the module boundaries are not expressing a clear direction. Resolve cycles by:

- moving orchestration to a higher-level module;
- publishing an event instead of making a reverse call;
- extracting a genuinely shared concept into the shared kernel;
- creating a new capability that owns the disputed behavior;
- splitting an overly broad module.

Do not solve a cycle by allowing both modules to access each other's internals.
