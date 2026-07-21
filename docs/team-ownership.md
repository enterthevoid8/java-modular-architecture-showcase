# Team Ownership and Scaling

Modules can become natural ownership units for teams without forcing distributed deployment.

## Ownership model

A team owns:

- the module's public API;
- its domain rules and use cases;
- its persistence and migrations;
- its emitted and consumed events;
- its operational dashboards and support documentation.

## Review boundaries

Changes inside `internal` normally require only the owning team's review. Changes to `api` packages affect consumers and should include compatibility analysis and reviews from dependent module owners.

## Dependency direction

Track module dependencies as a directed graph. New dependencies should express a real business relationship, remain narrow, and avoid cycles. A rapidly growing dependency fan-out may indicate that a module has mixed responsibilities.

## When to split a module

Consider splitting when the feature has distinct language, rules, data ownership, release cadence, or team ownership. Do not split solely because a folder has many files.

## When to extract a service

Extract only when independent deployment, scaling, isolation, regulatory boundaries, or organizational autonomy justify network, consistency, and operational costs.
