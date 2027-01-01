
package de.evote;

import de.evote.application.ErgebnisService;
import de.evote.application.eventhandler.AbstimmungGeschlossenHandler;
import de.evote.domain.ereignisse.AbstimmungGeschlossen;
import de.evote.domain.ergebnisauswertung.*;
import de.evote.domain.gemeinsam.DomaenenAusnahme;
import de.evote.domain.stimmabgabe.Stimmzettel;
import de.evote.domain.stimmabgabe.Teilnahme;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

class AbstimmungGeschlossenHandlerTest {

    private TestSzenario s;

    @BeforeEach
    void setUp() {

        s = new TestSzenario();

        var handler =
                new AbstimmungGeschlossenHandler(s.ergebnis);

        s.events.registriere(
                AbstimmungGeschlossen.class,
                handler
        );
    }

    @Test
    void ergebnisWirdAutomatischBerechnet() {

        s.zweiterBuerger();

        s.stimmabgabe.stimmeAbgeben("b1", "a1", "ja");
        s.stimmabgabe.stimmeAbgeben("b2", "a1", "ja");

        s.verwaltung.schliesseAbstimmung("admin", "a1");

        var ergebnis = s.results
                .findeNachAbstimmungId("a1")
                .orElseThrow();

        assertEquals(2L, ergebnis.gesamtstimmen());
        assertEquals(2L, ergebnis.stimmenFuer("ja"));
        assertEquals(0L, ergebnis.stimmenFuer("nein"));
        assertFalse(ergebnis.veroeffentlicht());
    }

    @Test
    void abstimmungOhneStimmenWirdBerechnet() {

        s.verwaltung.schliesseAbstimmung("admin", "a1");

        var ergebnis = s.results
                .findeNachAbstimmungId("a1")
                .orElseThrow();

        assertEquals(0L, ergebnis.gesamtstimmen());
        assertEquals(0L, ergebnis.stimmenFuer("ja"));
        assertEquals(0L, ergebnis.stimmenFuer("nein"));
    }

    @Test
    void ergebnisBleibtVorFreigabeUnsichtbar() {

        s.verwaltung.schliesseAbstimmung("admin", "a1");

        assertThrows(
                DomaenenAusnahme.class,
                () -> s.ergebnis.ladeErgebnis("a1")
        );
    }

    @Test
    void wiederholtesEventIstIdempotent() {

        s.verwaltung.schliesseAbstimmung("admin", "a1");

        var vorher = s.results
                .findeNachAbstimmungId("a1")
                .orElseThrow();

        s.events.publiziere(
                new AbstimmungGeschlossen(
                        "a1", TestSzenario.JETZT
                )
        );

        var nachher = s.results
                .findeNachAbstimmungId("a1")
                .orElseThrow();

        assertSame(vorher, nachher);
    }

    @Test
    void aktiveAbstimmungDarfNichtAusgewertetWerden() {

        assertThrows(
                DomaenenAusnahme.class,
                () -> s.events.publiziere(
                        new AbstimmungGeschlossen(
                                "a1", TestSzenario.JETZT
                        )
                )
        );

        assertTrue(
                s.results.findeNachAbstimmungId("a1").isEmpty()
        );
    }

    @Test
    void unbekannteAbstimmungWirdAbgelehnt() {

        assertThrows(
                DomaenenAusnahme.class,
                () -> s.events.publiziere(
                        new AbstimmungGeschlossen(
                                "unbekannt", TestSzenario.JETZT
                        )
                )
        );
    }

    @Test
    void unberechtigterBenutzerErzeugtKeinErgebnis() {

        assertThrows(
                DomaenenAusnahme.class,
                () -> s.verwaltung.schliesseAbstimmung(
                        "b1", "a1"
                )
        );

        assertTrue(
                s.results.findeNachAbstimmungId("a1").isEmpty()
        );

        assertTrue(s.events.ereignisse().stream()
                .noneMatch(e -> e instanceof AbstimmungGeschlossen));
    }

    @Test
    void ungueltigeStimmzettelVerhindernBerechnung() {

        s.votes.speichereAtomar(
                new Teilnahme(
                        "fake", "a1", TestSzenario.JETZT
                ),
                new Stimmzettel(
                        "x", "a1", "ungueltige-option"
                )
        );

        assertThrows(
                DomaenenAusnahme.class,
                () -> s.verwaltung.schliesseAbstimmung(
                        "admin", "a1"
                )
        );

        assertTrue(
                s.results.findeNachAbstimmungId("a1").isEmpty()
        );

        assertEquals(
                "GESCHLOSSEN",
                s.polls.findeNachId("a1")
                        .orElseThrow().status().name()
        );
    }

    @Test
    void erneutesEventErhaeltVeroeffentlichtesErgebnis() {

        s.verwaltung.schliesseAbstimmung("admin", "a1");

        s.ergebnis.veroeffentlicheErgebnis("admin", "a1");

        s.events.publiziere(
                new AbstimmungGeschlossen(
                        "a1", TestSzenario.JETZT
                )
        );

        assertTrue(
                s.ergebnis.ladeErgebnis("a1").veroeffentlicht()
        );
    }

    @Test
    void fehlgeschlageneVerarbeitungKannWiederholtWerden() {

        // Isoliertes Szenario mit simulierter Speicherstörung
        var basis = new TestSzenario();

        AtomicBoolean fehler = new AtomicBoolean(true);

        ErgebnisRepository repository = new ErgebnisRepository() {

            @Override
            public Optional<Abstimmungsergebnis> findeNachAbstimmungId(
                    String id) {
                return basis.results.findeNachAbstimmungId(id);
            }

            @Override
            public void speichere(Abstimmungsergebnis ergebnis) {

                if (fehler.get()) {
                    throw new IllegalStateException(
                            "Simulierter Speicherfehler"
                    );
                }

                basis.results.speichere(ergebnis);
            }
        };

        var service = new ErgebnisService(
                basis.users, basis.polls, basis.votes,
                repository, new ErgebnisBerechnungsService(),
                basis.tx, basis.events, basis.clock
        );

        basis.events.registriere(
                AbstimmungGeschlossen.class,
                new AbstimmungGeschlossenHandler(service)
        );

        assertThrows(
                IllegalStateException.class,
                () -> basis.verwaltung.schliesseAbstimmung(
                        "admin", "a1"
                )
        );

        assertTrue(
                basis.results.findeNachAbstimmungId("a1").isEmpty()
        );

        fehler.set(false);

        var event = basis.events.ereignisse().stream()
                .filter(AbstimmungGeschlossen.class::isInstance)
                .map(AbstimmungGeschlossen.class::cast)
                .findFirst()
                .orElseThrow();

        basis.events.publiziere(event);

        assertTrue(
                basis.results.findeNachAbstimmungId("a1").isPresent()
        );
    }
}
