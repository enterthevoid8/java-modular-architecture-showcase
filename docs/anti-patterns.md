# Common Modular Architecture Anti-patterns

## Package by technical layer only

```text
controllers/
services/
repositories/
entities/
```

This structure scatters each business change across the whole codebase and encourages every service to access every repository.

## Shared database as an integration API

When modules read and update each other's tables directly, database schemas become accidental public contracts. Ownership and invariants become unclear.

## Public internals

A class being `public` in Java does not mean it belongs in the module API. Consumers should import only documented API packages.

## The common-module dumping ground

Moving code into `common` to solve every dependency problem creates a highly coupled pseudo-module. Shared code should be small and stable.

## Chatty cross-module calls

Many tiny calls across boundaries increase coupling and make future extraction difficult. Design task-oriented APIs that transfer enough information for a use case.

## Bidirectional module dependencies

Mutual imports hide unclear ownership. Introduce a higher-level orchestration, public event, or new capability instead.

## Framework annotations in every contract

When module APIs expose controller, ORM, or vendor types, infrastructure choices leak across boundaries. Keep contracts in plain language and plain data.
