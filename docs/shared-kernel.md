# Shared Kernel Guidelines

A shared folder is useful and dangerous. Without discipline, it becomes a dumping ground that couples every feature to accidental abstractions.

## Admission criteria

Add something to `shared` only when all are true:

1. At least two features need the same concept now.
2. The semantics are identical in those features.
3. The concept is stable enough to coordinate changes.
4. No feature is the obvious business owner.
5. Sharing is simpler than duplication.

`Money` qualifies because currency-safe arithmetic has the same meaning across Catalog and Ordering. `Product`, however, belongs to Catalog even though Ordering refers to products. Ordering uses the Catalog API's `ProductId` and reservation DTO rather than sharing the Product entity.

## Shared versus platform

- `shared` contains framework-neutral contracts and value types.
- `platform` contains concrete technical implementations used to run the application.

For example, `EventBus` is a shared contract; `SynchronousEventBus` is a platform implementation.

## Warning signs

Reconsider a shared abstraction named:

- `BaseService`
- `CommonManager`
- `GenericRepository`
- `Utils`
- `Helper`
- `GlobalContext`

Names this broad often conceal unrelated responsibilities and create hidden coupling.
