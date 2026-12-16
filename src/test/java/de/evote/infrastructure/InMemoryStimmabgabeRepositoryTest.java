package de.evote.infrastructure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

import de.evote.domain.StimmabgabeRepository;
import de.evote.domain.Stimmzettel;
import de.evote.domain.Teilnahme;

class InMemoryStimmabgabeRepositoryTest {

    private static final Instant ZEITPUNKT = Instant.parse("2026-12-15T12:00:00Z");

    private final StimmabgabeRepository repository = new InMemoryStimmabgabeRepository();

    private void speichere(String buergerId, String abstimmungId, String optionId) {
        repository.speichern(new Teilnahme(buergerId, abstimmungId, ZEITPUNKT),
                new Stimmzettel(buergerId + "-zettel", abstimmungId, optionId, ZEITPUNKT));
    }

    @Test
    void nachDemSpeichernHatDerBuergerTeilgenommen() {
        speichere("b1", "a1", "ja");

        assertTrue(repository.hatTeilgenommen("b1", "a1"));
    }

    @Test
    void teilnahmeGiltNurFuerDieseAbstimmung() {
        speichere("b1", "a1", "ja");

        assertFalse(repository.hatTeilgenommen("b1", "a2"));
    }

    @Test
    void zweiteTeilnahmeWirdAbgelehnt() {
        speichere("b1", "a1", "ja");

        assertThrows(IllegalStateException.class, () -> speichere("b1", "a1", "nein"));
        assertEquals(1, repository.findeStimmzettel("a1").size());
    }

    @Test
    void stimmzettelWerdenProAbstimmungGefunden() {
        speichere("b1", "a1", "ja");
        speichere("b2", "a1", "nein");
        speichere("b1", "a2", "ja");

        assertEquals(List.of("ja", "nein"),
                repository.findeStimmzettel("a1").stream().map(Stimmzettel::getOptionId).toList());
    }
}
