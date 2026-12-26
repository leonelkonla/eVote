package de.evote.domain.stimmabgabe;

import de.evote.domain.gemeinsam.Pruefung;
import java.time.Instant;
import java.util.Objects;

/** Contains voter identity but no selected option. */
public record Teilnahme(String buergerId, String abstimmungId, Instant teilgenommenAm) {
    public Teilnahme {
        buergerId = Pruefung.text(buergerId, "Bürger-ID");
        abstimmungId = Pruefung.text(abstimmungId, "Abstimmungs-ID");
        Objects.requireNonNull(teilgenommenAm);
    }
}
