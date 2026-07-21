# ADR 0004: Keep the shared kernel small

## Status

Accepted.

## Context

A broad common module becomes a high-coupling dependency and often hides unclear business ownership.

## Decision

Share only stable, semantically identical concepts with no obvious feature owner. Keep concrete runtime technology in `platform`, not `shared`.

## Consequences

Some duplication remains within features. Shared changes are rare and intentional. Feature entities and repositories never move into a generic common package merely for reuse.
