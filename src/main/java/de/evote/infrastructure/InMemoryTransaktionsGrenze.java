package de.evote.infrastructure;

import de.evote.domain.gemeinsam.TransaktionsGrenze;
import java.util.Objects;
import java.util.function.Supplier;

/** Single-JVM shared monitor for all service operations; not ACID/database persistence. */
public final class InMemoryTransaktionsGrenze implements TransaktionsGrenze {
    @Override public synchronized <T> T ausfuehren(Supplier<T> arbeit) {
        return Objects.requireNonNull(arbeit).get();
    }
}
