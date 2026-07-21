# Production Hardening Roadmap

The repository intentionally uses in-memory adapters and synchronous events so the architecture remains visible. A production implementation should preserve the module contracts while adding operational guarantees.

## Transactions and event delivery

Use one transaction for a module's state change and an outbox record. A background publisher can deliver outbox events to a broker. Consumers should be idempotent and track processed event identifiers.

## Persistence ownership

Give every module explicit schema or table ownership. Database migrations should be organized by module. Other modules should not bypass APIs by querying private tables.

## Failure handling

Define timeouts, retries, circuit breakers, and compensation at module boundaries. Avoid retries around non-idempotent operations unless an idempotency key is available.

## Observability

Attach correlation IDs to commands and events. Emit structured logs, traces, and metrics per module. Useful metrics include API latency, event lag, failed reservations, and compensation counts.

## Security

Keep authentication at delivery boundaries and authorization close to the owning use case. Do not expose persistence entities as authorization models. Audit sensitive commands and administrative changes.

## Versioning

Treat public module APIs and integration events as contracts. Prefer additive changes, explicit versions for durable messages, and consumer-driven compatibility tests before extraction to separate services.
