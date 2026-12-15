package de.evote.infrastructure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

import de.evote.domain.Abstimmung;
import de.evote.domain.AbstimmungRepository;
import de.evote.domain.Abstimmungszeitraum;

class InMemoryAbstimmungRepositoryTest {

    private static final Abstimmungszeitraum ZEITRAUM = new Abstimmungszeitraum(
            Instant.parse("2026-12-01T00:00:00Z"), Instant.parse("2026-12-31T00:00:00Z"));

    private final AbstimmungRepository repository = new InMemoryAbstimmungRepository();

    private Abstimmung abstimmung(String id) {
        return new Abstimmung(id, "Titel " + id, "Beschreibung " + id, ZEITRAUM);
    }

    @Test
    void gespeicherteAbstimmungWirdGefunden() {
        Abstimmung abstimmung = abstimmung("a1");
        repository.speichern(abstimmung);

        assertSame(abstimmung, repository.findeNachId("a1").orElseThrow());
    }

    @Test
    void unbekannteIdLiefertLeeresErgebnis() {
        assertTrue(repository.findeNachId("gibt-es-nicht").isEmpty());
    }

    @Test
    void findeAlleLiefertAlleGespeichertenAbstimmungen() {
        repository.speichern(abstimmung("a1"));
        repository.speichern(abstimmung("a2"));

        assertEquals(List.of("a1", "a2"),
                repository.findeAlle().stream().map(Abstimmung::getId).toList());
    }

    @Test
    void erneutesSpeichernUeberschreibtStattZuVerdoppeln() {
        repository.speichern(abstimmung("a1"));
        repository.speichern(abstimmung("a1"));

        assertEquals(1, repository.findeAlle().size());
    }
}
