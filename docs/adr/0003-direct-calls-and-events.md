# ADR 0003: Use direct APIs for decisions and events for reactions

## Status

Accepted.

## Context

Using direct calls for every collaboration creates knowledge of all downstream behavior. Using events for every interaction obscures required responses and failure semantics.

## Decision

Use a direct module API when the caller requires an answer to finish its decision. Publish an event when announcing a completed fact to independent consumers.

Ordering directly checks Customers and reserves Catalog inventory. Notifications reacts to `CustomerRegistered` and `OrderPlaced` events.

## Consequences

Critical flows remain explicit while optional reactions stay decoupled. Production event delivery will require durability, retries, idempotency, and observability.
