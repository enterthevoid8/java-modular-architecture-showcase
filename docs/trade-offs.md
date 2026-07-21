# Trade-offs and Alternatives

## Benefits

- Business capabilities are easier to locate and understand.
- Teams can own modules with fewer merge conflicts.
- Public contracts limit the blast radius of internal changes.
- Tests can target modules independently.
- Features are better prepared for later service extraction.

## Costs

- Public contracts require deliberate design.
- Similar local patterns may be duplicated across modules.
- Cross-module reporting is less convenient than arbitrary database joins.
- Event-driven reactions require attention to failure handling and consistency.
- A shared kernel needs governance.

## This showcase is intentionally simple

The event bus is synchronous and in memory. Repositories are also in memory. Production systems may require transactions, durable messaging, retries, idempotency, observability, authorization, and database migration ownership.

Those concerns should be added behind module contracts rather than allowing them to erase boundaries.

## Modular monolith versus microservices

Start with a modular monolith when independent deployment is not yet necessary. Extract a module only when operational or organizational needs justify the cost of distribution.

Good module boundaries make extraction possible; they do not make extraction mandatory.

## Java Platform Module System

This project enforces boundaries through packages and tests so it remains easy to run. A larger system can strengthen enforcement with separate build modules, JPMS descriptors, Gradle/Maven dependency constraints, or tools such as ArchUnit. The conceptual dependency rules remain the same.
