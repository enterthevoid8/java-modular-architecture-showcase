# Contributing

## Before changing code

1. Identify the business module that owns the behavior.
2. Prefer changing that module's internals without expanding its public API.
3. Add a public contract only when another module genuinely needs the capability.
4. Keep shared code small; duplication is often safer than a premature universal abstraction.

## Required checks

```bash
./scripts/test.sh
```

The command compiles with all Java lint warnings treated as errors and runs behavior, integration, presentation, and architecture tests.

## Pull-request checklist

- [ ] The change is located in the owning feature.
- [ ] Cross-feature imports target only `api` packages.
- [ ] No internal domain entity crosses a module boundary.
- [ ] Direct calls are used only when an immediate response is required.
- [ ] Events represent completed facts rather than hidden commands.
- [ ] New shared code meets the admission criteria in `docs/shared-kernel.md`.
- [ ] Module and architecture tests cover the change.
- [ ] Documentation reflects new contracts or dependency directions.
