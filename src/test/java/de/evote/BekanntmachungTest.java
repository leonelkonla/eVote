
package de.evote;

import de.evote.domain.ergebnisauswertung.Bekanntmachung;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class BekanntmachungTest {

    private static final Instant JETZT =
            Instant.parse("2026-11-02T12:00:00Z");

    @Test
    void gueltigeBekanntmachungWirdErstellt() {

        var bekanntmachung =
                new Bekanntmachung("a1", JETZT);

        assertEquals(
                "a1", bekanntmachung.abstimmungId()
        );

        assertEquals(
                JETZT, bekanntmachung.veroeffentlichtAm()
        );
    }

    @Test
    void leereAbstimmungIdWirdAbgelehnt() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Bekanntmachung("", JETZT)
        );
    }

    @Test
    void abstimmungIdNurMitLeerzeichenWirdAbgelehnt() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Bekanntmachung("   ", JETZT)
        );
    }

    @Test
    void fehlendeAbstimmungIdWirdAbgelehnt() {

        assertThrows(
                NullPointerException.class,
                () -> new Bekanntmachung(null, JETZT)
        );
    }

    @Test
    void fehlenderZeitpunktWirdAbgelehnt() {

        assertThrows(
                NullPointerException.class,
                () -> new Bekanntmachung("a1", null)
        );
    }
}
