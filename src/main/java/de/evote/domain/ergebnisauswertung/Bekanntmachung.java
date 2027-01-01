
package de.evote.domain.ergebnisauswertung;

import java.time.Instant;
import java.util.Objects;

public record Bekanntmachung(
        String abstimmungId,
        Instant veroeffentlichtAm
) {

    public Bekanntmachung {

        Objects.requireNonNull(
                abstimmungId,
                "Abstimmungs-ID darf nicht null sein"
        );

        Objects.requireNonNull(
                veroeffentlichtAm,
                "Zeitpunkt darf nicht null sein"
        );

        if (abstimmungId.isBlank()) {

            throw new IllegalArgumentException(
                    "Abstimmungs-ID darf nicht leer sein"
            );
        }
    }
}
