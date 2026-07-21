# Adding a Module

Use this sequence to add a new capability such as Shipping.

## 1. Name the business capability

Choose a name that reflects business language and ownership. Prefer `shipping` over `shippingService` or `shippingManager`.

## 2. Define the public API first

Create:

```text
modules/shipping/api/
```

Possible contracts:

```java
public interface Shipping {
    ShipmentView arrange(ArrangeShipment command);
}
```

Keep transport frameworks, persistence annotations, and internal entities out of the API.

## 3. Implement a cohesive internal slice

Create domain rules, an application service, and feature-owned adapters under `internal`. Do not place the new code in global controller, service, or repository folders.

## 4. Identify collaboration style

- Use a direct public API for information required immediately.
- Subscribe to a public event for independent reactions.
- Publish a public event after a business fact is committed.

For example, Shipping could subscribe to `OrderPlaced`, create a shipment, and publish `ShipmentArranged`.

## 5. Add a module entry point

Provide a small `ShippingModule` factory that constructs internal objects and exposes only API interfaces.

## 6. Wire it in bootstrap

The composition root may import concrete module entry points. No existing feature should instantiate Shipping directly.

## 7. Add tests

Include:

- domain invariant tests;
- API-level module tests;
- integration tests for events or direct collaboration;
- architecture tests if a new dependency rule is introduced.

## Exercises

1. **Promotions:** expose a price-adjustment API used by Ordering. Decide whether promotion evaluation belongs before or after inventory reservation.
2. **Payments:** add authorization as a direct dependency required before order acceptance. Model rollback when authorization succeeds but persistence fails.
3. **Shipping:** react to `OrderPlaced` and keep Ordering unaware of shipping details.
4. **Reporting:** create a projection from public events without querying internal repositories.
5. **Persistence:** replace one in-memory repository with a file or database adapter without changing consumers.
6. **Module extraction:** move Notifications into a separate process while preserving its event contract.
