package de.evote.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.evote.domain.AbstimmungRepository;
import de.evote.domain.Abstimmungsoption;
import de.evote.domain.Abstimmungszeitraum;
import de.evote.domain.StimmabgabeRepository;
import de.evote.domain.StimmeAbgegeben;
import de.evote.infrastructure.InMemoryAbstimmungRepository;
import de.evote.infrastructure.InMemoryStimmabgabeRepository;

class StimmabgabeServiceTest {

    private static final Instant IM_ZEITRAUM = Instant.parse("2026-12-15T12:00:00Z");
    private static final Instant NACH_ENDE = Instant.parse("2027-01-01T00:00:00Z");

    private final AbstimmungRepository abstimmungRepository = new InMemoryAbstimmungRepository();
    private final StimmabgabeRepository stimmabgabeRepository = new InMemoryStimmabgabeRepository();
    private final StimmabgabeService service =
            new StimmabgabeService(abstimmungRepository, stimmabgabeRepository);

    @BeforeEach
    void laufendeAbstimmungAnlegen() {
        AbstimmungService abstimmungService = new AbstimmungService(abstimmungRepository);
        abstimmungService.erstelleAbstimmung("a1", "Neuer Spielplatz", "Soll gebaut werden?",
                new Abstimmungszeitraum(Instant.parse("2026-12-01T00:00:00Z"),
                        Instant.parse("2026-12-31T00:00:00Z")));
        abstimmungService.optionHinzufuegen("a1", new Abstimmungsoption("ja", "Ja"));
        abstimmungService.optionHinzufuegen("a1", new Abstimmungsoption("nein", "Nein"));
        abstimmungService.starteAbstimmung("a1");
    }

    @Test
    void gueltigeStimmeWirdGespeichertUndGemeldet() {
        StimmeAbgegeben event = service.stimmeAbgeben("b1", "a1", "ja", IM_ZEITRAUM);

        assertEquals(new StimmeAbgegeben("a1", "ja", IM_ZEITRAUM), event);
        assertTrue(stimmabgabeRepository.hatTeilgenommen("b1", "a1"));
        assertEquals(1, stimmabgabeRepository.findeStimmzettel("a1").size());
    }

    @Test
    void zweiteStimmeDesselbenBuergersWirdAbgelehnt() {
        service.stimmeAbgeben("b1", "a1", "ja", IM_ZEITRAUM);

        assertThrows(StimmabgabeAbgelehntException.class,
                () -> service.stimmeAbgeben("b1", "a1", "nein", IM_ZEITRAUM));
        assertEquals(1, stimmabgabeRepository.findeStimmzettel("a1").size());
    }

    @Test
    void stimmeFuerUnbekannteOptionWirdAbgelehnt() {
        assertThrows(StimmabgabeAbgelehntException.class,
                () -> service.stimmeAbgeben("b1", "a1", "vielleicht", IM_ZEITRAUM));
    }

    @Test
    void stimmeNachDemEndeWirdAbgelehnt() {
        assertThrows(StimmabgabeAbgelehntException.class,
                () -> service.stimmeAbgeben("b1", "a1", "ja", NACH_ENDE));
    }

    @Test
    void abgelehnteStimmeVerbrauchtKeineTeilnahme() {
        assertThrows(StimmabgabeAbgelehntException.class,
                () -> service.stimmeAbgeben("b1", "a1", "vielleicht", IM_ZEITRAUM));

        service.stimmeAbgeben("b1", "a1", "ja", IM_ZEITRAUM);

        assertEquals(1, stimmabgabeRepository.findeStimmzettel("a1").size());
    }

    @Test
    void stimmeFuerUnbekannteAbstimmungWirdGemeldet() {
        assertThrows(AbstimmungNichtGefundenException.class,
                () -> service.stimmeAbgeben("b1", "gibt-es-nicht", "ja", IM_ZEITRAUM));
    }
}
