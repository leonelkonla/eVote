package de.evote.domain.ereignisse;

import de.evote.domain.gemeinsam.DomainEvent;
import java.time.Instant;
import java.util.Objects;

/** No voter ID and no option ID: minimize correlatable event payload. */
public record StimmeAbgegeben(String abstimmungId, Instant eingetretenAm) implements DomainEvent {
    public StimmeAbgegeben { Objects.requireNonNull(abstimmungId); Objects.requireNonNull(eingetretenAm); }
}
