# Verification

Verified on July 17, 2026 with OpenJDK 21 while compiling the project for Java 17 compatibility.

```text
Result: 30 passed, 0 failed, 30 total
```

The verification covers:

- shared money and parsing utilities;
- customer registration, validation, uniqueness, and events;
- catalog creation, lookup, stock reservation, release, and errors;
- ordering collaboration, totals, events, and compensation;
- notification event subscriptions;
- console command translation and readable errors;
- full application integration;
- architectural dependency rules.

Reproduce it from the repository root:

```bash
./scripts/test.sh
./scripts/run.sh demo
```
