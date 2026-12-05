package de.evote.domain;

import java.time.Instant;

public record AbstimmungGeschlossen(
        String abstimmungId,
        Instant zeitpunkt
) {
}