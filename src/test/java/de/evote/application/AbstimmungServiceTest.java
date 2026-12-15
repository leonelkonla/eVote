package de.evote.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

import de.evote.domain.Abstimmung;
import de.evote.domain.AbstimmungGeschlossen;
import de.evote.domain.AbstimmungRepository;
import de.evote.domain.Abstimmungsoption;
import de.evote.domain.Abstimmungsstatus;
import de.evote.domain.Abstimmungszeitraum;
import de.evote.infrastructure.InMemoryAbstimmungRepository;

class AbstimmungServiceTest {

    private static final Abstimmungszeitraum ZEITRAUM = new Abstimmungszeitraum(
            Instant.parse("2026-12-01T00:00:00Z"), Instant.parse("2026-12-31T00:00:00Z"));
    private static final Instant IM_ZEITRAUM = Instant.parse("2026-12-15T12:00:00Z");

    private final AbstimmungRepository repository = new InMemoryAbstimmungRepository();
    private final AbstimmungService service = new AbstimmungService(repository);

    private void erstelle(String id) {
        service.erstelleAbstimmung(id, "Titel " + id, "Beschreibung " + id, ZEITRAUM);
    }

    private void erstelleUndStarte(String id) {
        erstelle(id);
        service.optionHinzufuegen(id, new Abstimmungsoption("ja", "Ja"));
        service.optionHinzufuegen(id, new Abstimmungsoption("nein", "Nein"));
        service.starteAbstimmung(id);
    }

    @Test
    void erstellteAbstimmungWirdGespeichert() {
        erstelle("a1");

        assertTrue(repository.findeNachId("a1").isPresent());
    }

    @Test
    void erstellenMitVorhandenerIdWirdAbgelehnt() {
        erstelle("a1");

        assertThrows(IllegalArgumentException.class, () -> erstelle("a1"));
    }

    @Test
    void gestarteteAbstimmungIstAktiv() {
        erstelleUndStarte("a1");

        assertEquals(Abstimmungsstatus.AKTIV, repository.findeNachId("a1").orElseThrow().getStatus());
    }

    @Test
    void schliessenLiefertEventUndSchliesstAbstimmung() {
        erstelleUndStarte("a1");

        AbstimmungGeschlossen event = service.schliesseAbstimmung("a1", IM_ZEITRAUM);

        assertEquals(new AbstimmungGeschlossen("a1", IM_ZEITRAUM), event);
        assertEquals(Abstimmungsstatus.GESCHLOSSEN, repository.findeNachId("a1").orElseThrow().getStatus());
    }

    @Test
    void unbekannteAbstimmungWirdGemeldet() {
        assertThrows(AbstimmungNichtGefundenException.class, () -> service.starteAbstimmung("gibt-es-nicht"));
    }

    @Test
    void uebersichtZeigtNurAktiveAbstimmungen() {
        erstelle("entwurf");
        erstelleUndStarte("laufend");
        erstelleUndStarte("beendet");
        service.schliesseAbstimmung("beendet", IM_ZEITRAUM);

        assertEquals(List.of("laufend"),
                service.aktiveAbstimmungen(IM_ZEITRAUM).stream().map(Abstimmung::getId).toList());
    }
}
