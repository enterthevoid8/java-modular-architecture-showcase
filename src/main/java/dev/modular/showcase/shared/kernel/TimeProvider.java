package dev.modular.showcase.shared.kernel;

import java.time.Instant;

public interface TimeProvider {
    Instant now();
}
