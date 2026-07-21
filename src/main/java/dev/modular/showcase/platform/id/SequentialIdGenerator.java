package dev.modular.showcase.platform.id;

import dev.modular.showcase.shared.kernel.IdGenerator;

import java.util.HashMap;
import java.util.Map;

public final class SequentialIdGenerator implements IdGenerator {
    private final Map<String, Long> sequences = new HashMap<>();

    @Override
    public synchronized String nextId(String namespace) {
        long next = sequences.merge(namespace, 1L, Long::sum);
        return namespace + "-" + next;
    }
}
