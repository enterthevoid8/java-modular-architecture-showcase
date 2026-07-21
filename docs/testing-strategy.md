# Testing Strategy

## Shared-component tests

Value types and reusable utilities are tested directly. These tests are fast and framework-free.

## Module tests

Each feature is tested through its public API wherever possible. This protects behavior while allowing internal refactoring.

Examples:

- Customers rejects duplicate email addresses.
- Catalog enforces inventory limits.
- Ordering rejects unknown customers and rolls back partial reservations.
- Notifications reacts to public events.

## Integration tests

The end-to-end test composes real in-memory modules and verifies their collaboration through public contracts and events.

## Presentation tests

The console is given module API interfaces and an in-memory output stream. Tests verify request parsing and error mapping without starting a server or process.

## Architecture tests

Structural rules are executable. The source scanner detects forbidden imports, including:

- shared code depending on features;
- one feature accessing another feature's internals;
- presentation accessing internal implementations;
- domain code depending on application or infrastructure.

Architecture tests are useful because documentation alone does not prevent gradual erosion.
