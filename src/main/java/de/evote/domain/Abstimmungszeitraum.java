package de.evote.domain;

import java.time.Instant;

public final class Abstimmungszeitraum {

    private final Instant beginn;
    private final Instant ende;

    public Abstimmungszeitraum(Instant beginn, Instant ende) {
        if (beginn == null || ende == null) {
            throw new IllegalArgumentException("Beginn und Ende müssen angegeben werden");
        }
        if (!beginn.isBefore(ende)) {
            throw new IllegalArgumentException("Beginn muss vor dem Ende liegen");
        }
        this.beginn = beginn;
        this.ende = ende;
    }

    public Instant getBeginn() {
        return beginn;
    }

    public Instant getEnde() {
        return ende;
    }

    // Beginn gehört zum Zeitraum, Ende nicht
    public boolean enthaelt(Instant zeitpunkt) {
        return !zeitpunkt.isBefore(beginn) && zeitpunkt.isBefore(ende);
    }
}
