package de.evote.domain.gemeinsam;

import java.time.Instant;

public interface DomainEvent {
    String abstimmungId();
    Instant eingetretenAm();
}
