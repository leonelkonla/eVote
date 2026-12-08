
package de.evote.domain;

import java.time.Instant;

public record ErgebnisVeroeffentlicht(
        String abstimmungId,
        Instant zeitpunkt
) {
}