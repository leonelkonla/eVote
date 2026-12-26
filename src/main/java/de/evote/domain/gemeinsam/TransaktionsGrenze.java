package de.evote.domain.gemeinsam;

import java.util.function.Supplier;

/** A single atomic boundary for related operations; not a DB transaction. */
public interface TransaktionsGrenze {
    <T> T ausfuehren(Supplier<T> arbeit);
}
