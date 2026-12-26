package de.evote;

import de.evote.domain.abstimmungsverwaltung.Abstimmungszeitraum;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;

class AbstimmungszeitraumTest {
    final Instant start = Instant.parse("2026-11-02T10:00:00Z");
    final Instant ende = Instant.parse("2026-11-02T18:00:00Z");
    @Test void akzeptiertGueltigenZeitraum() {
        var z = new Abstimmungszeitraum(start, ende);
        assertEquals(start, z.beginn()); assertEquals(ende, z.ende());
    }
    @Test void endeVorBeginnUngueltig() {
        assertThrows(IllegalArgumentException.class, () -> new Abstimmungszeitraum(ende, start));
    }
    @Test void endeGleichBeginnUngueltig() {
        assertThrows(IllegalArgumentException.class, () -> new Abstimmungszeitraum(start, start));
    }
    @Test void nullBeginnUngueltig() {
        assertThrows(NullPointerException.class, () -> new Abstimmungszeitraum(null, ende));
    }
    @Test void nullEndeUngueltig() {
        assertThrows(NullPointerException.class, () -> new Abstimmungszeitraum(start, null));
    }
    @Test void beginnIstInklusiv() {
        assertTrue(new Abstimmungszeitraum(start, ende).enthaelt(start));
    }
    @Test void endeIstExklusiv() {
        assertFalse(new Abstimmungszeitraum(start, ende).enthaelt(ende));
    }
    @Test void punktDavorUndDanachUngueltig() {
        var z = new Abstimmungszeitraum(start, ende);
        assertFalse(z.enthaelt(start.minusNanos(1)));
        assertFalse(z.enthaelt(ende.plusNanos(1)));
    }
    @Test void innenGueltig() {
        assertTrue(new Abstimmungszeitraum(start, ende).enthaelt(start.plusNanos(1)));
    }
    @Test void nullZeitpunktUngueltig() {
        assertThrows(NullPointerException.class,
            () -> new Abstimmungszeitraum(start, ende).enthaelt(null));
    }
}
