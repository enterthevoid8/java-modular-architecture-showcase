package dev.modular.showcase.modules.ordering.internal.domain;

import dev.modular.showcase.modules.catalog.api.StockReservation;
import dev.modular.showcase.modules.ordering.api.OrderLineView;

import java.util.Objects;

public record OrderLine(StockReservation reservation) {
    public OrderLine {
        Objects.requireNonNull(reservation, "reservation");
    }

    public OrderLineView view() {
        return new OrderLineView(
                reservation.productId(),
                reservation.productName(),
                reservation.quantity(),
                reservation.unitPrice(),
                reservation.lineTotal()
        );
    }
}
