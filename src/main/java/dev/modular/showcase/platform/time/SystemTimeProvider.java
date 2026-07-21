package dev.modular.showcase.platform.time;

import dev.modular.showcase.shared.kernel.TimeProvider;

import java.time.Instant;

public final class SystemTimeProvider implements TimeProvider {
    @Override
    public Instant now() {
        return Instant.now();
    }
}
