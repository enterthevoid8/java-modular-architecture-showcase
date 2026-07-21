package dev.modular.showcase.shared;

import dev.modular.showcase.shared.kernel.Money;
import dev.modular.showcase.testsupport.Assertions;
import dev.modular.showcase.testsupport.Test;

public final class MoneyTest {
    @Test
    void addsMoneyInTheSameCurrency() {
        Assertions.assertEquals(Money.of("12.50", "USD"), Money.of("10", "USD").add(Money.of("2.5", "USD")));
    }

    @Test
    void multipliesByQuantity() {
        Assertions.assertEquals(Money.of("29.97", "USD"), Money.of("9.99", "USD").multiply(3));
    }

    @Test
    void rejectsCurrencyMismatch() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> Money.of("1", "USD").add(Money.of("1", "EUR")));
    }

    @Test
    void rejectsNegativeValues() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> Money.of("-0.01", "USD"));
    }
}
