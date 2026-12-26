package de.evote.domain.ereignisse;

import de.evote.domain.gemeinsam.DomainEvent;
import java.time.Instant;
import java.util.Objects;

public record AbstimmungGestartet(String abstimmungId, Instant eingetretenAm) implements DomainEvent {
    public AbstimmungGestartet { Objects.requireNonNull(abstimmungId); Objects.requireNonNull(eingetretenAm); }
}

