# ADR 0001: Organize by business feature

## Status

Accepted.

## Context

A global layer-first tree spreads one business change across controller, service, repository, and entity folders. As the codebase grows, technical proximity replaces business cohesion.

## Decision

Organize source primarily by business feature. Each feature owns its public API and internal domain, application, and infrastructure code.

## Consequences

Feature work is easier to discover and isolate. Some technical patterns are repeated locally, which is accepted to avoid coupling unrelated features through generic abstractions.
