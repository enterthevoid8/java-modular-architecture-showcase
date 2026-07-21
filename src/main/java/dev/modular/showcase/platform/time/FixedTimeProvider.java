package dev.modular.showcase.platform.time;

import dev.modular.showcase.shared.kernel.TimeProvider;

import java.time.Instant;
import java.util.Objects;

public final class FixedTimeProvider implements TimeProvider {
    private Instant current;

    public FixedTimeProvider(Instant current) {
        this.current = Objects.requireNonNull(current, "current");
    }

    @Override
    public Instant now() {
        return current;
    }

    public void advanceTo(Instant next) {
        if (next.isBefore(current)) {
            throw new IllegalArgumentException("Time cannot move backwards");
        }
        current = next;
    }
}
