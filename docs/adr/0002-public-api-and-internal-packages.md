# ADR 0002: Expose explicit module APIs

## Status

Accepted.

## Context

Java visibility alone does not define an architectural boundary. Public implementation classes can be imported accidentally by any package.

## Decision

Every feature exposes contracts from an `api` package. Implementation code lives under `internal`. Other features and presentation adapters may import only the API package.

## Consequences

Internal refactoring has a smaller blast radius. API changes require more care and compatibility thinking. Source-based architecture tests enforce the rule.
