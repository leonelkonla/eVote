package de.evote.domain.ereignisse;

import de.evote.domain.gemeinsam.DomainEvent;
import java.time.Instant;
import java.util.Objects;

public record AbstimmungGeschlossen(String abstimmungId, Instant eingetretenAm) implements DomainEvent {
    public AbstimmungGeschlossen { Objects.requireNonNull(abstimmungId); Objects.requireNonNull(eingetretenAm); }
}
