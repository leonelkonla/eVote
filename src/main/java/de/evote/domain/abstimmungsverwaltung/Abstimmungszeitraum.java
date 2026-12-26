package de.evote.domain.abstimmungsverwaltung;

import java.time.Instant;
import java.util.Objects;

public record Abstimmungszeitraum(Instant beginn, Instant ende) {
    public Abstimmungszeitraum {
        Objects.requireNonNull(beginn, "Beginn ist erforderlich");
        Objects.requireNonNull(ende, "Ende ist erforderlich");
        if (!ende.isAfter(beginn)) {
            throw new IllegalArgumentException("Ende muss nach Beginn liegen");
        }
    }
    /** Closed/open interval [beginn, ende). */
    public boolean enthaelt(Instant zeitpunkt) {
        Objects.requireNonNull(zeitpunkt, "Zeitpunkt ist erforderlich");
        return !zeitpunkt.isBefore(beginn) && zeitpunkt.isBefore(ende);
    }
}
