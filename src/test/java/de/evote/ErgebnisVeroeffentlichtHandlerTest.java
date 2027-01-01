
package de.evote;

import de.evote.application.BekanntmachungService;
import de.evote.application.eventhandler.AbstimmungGeschlossenHandler;
import de.evote.application.eventhandler.ErgebnisVeroeffentlichtHandler;
import de.evote.domain.ereignisse.AbstimmungGeschlossen;
import de.evote.domain.ereignisse.ErgebnisVeroeffentlicht;
import de.evote.domain.ergebnisauswertung.Bekanntmachung;
import de.evote.domain.gemeinsam.DomaenenAusnahme;
import de.evote.infrastructure.InMemoryBekanntmachungRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ErgebnisVeroeffentlichtHandlerTest {

    private TestSzenario s;

    private InMemoryBekanntmachungRepository repository;

    private BekanntmachungService service;

    @BeforeEach
    void setUp() {

        s = new TestSzenario();

        repository =
                new InMemoryBekanntmachungRepository();

        service = new BekanntmachungService(
                s.ergebnis,
                repository,
                s.tx
        );

        // Handler aus Schritt 2
        s.events.registriere(
                AbstimmungGeschlossen.class,
                new AbstimmungGeschlossenHandler(
                        s.ergebnis
                )
        );

        // Neuer Handler aus Schritt 3
        s.events.registriere(
                ErgebnisVeroeffentlicht.class,
                new ErgebnisVeroeffentlichtHandler(
                        service
                )
        );
    }

    @Test
    void veroeffentlichungErzeugtBekanntmachung() {

        s.verwaltung.schliesseAbstimmung("admin", "a1");

        s.ergebnis.veroeffentlicheErgebnis("admin", "a1");

        var bekanntmachung = repository
                .findeNachAbstimmungId("a1")
                .orElseThrow();

        assertEquals(
                "a1", bekanntmachung.abstimmungId()
        );

        assertEquals(
                TestSzenario.JETZT,
                bekanntmachung.veroeffentlichtAm()
        );
    }

    @Test
    void schliessungAlleinErzeugtKeineBekanntmachung() {

        s.verwaltung.schliesseAbstimmung("admin", "a1");

        assertTrue(
                repository.findeAlle().isEmpty()
        );
    }

    @Test
    void unveroeffentlichtesErgebnisWirdAbgelehnt() {

        s.verwaltung.schliesseAbstimmung("admin", "a1");

        assertThrows(
                DomaenenAusnahme.class,
                () -> s.events.publiziere(
                        new ErgebnisVeroeffentlicht(
                                "a1", TestSzenario.JETZT
                        )
                )
        );

        assertTrue(repository.findeAlle().isEmpty());
    }

    @Test
    void unbekanntesErgebnisWirdAbgelehnt() {

        assertThrows(
                DomaenenAusnahme.class,
                () -> s.events.publiziere(
                        new ErgebnisVeroeffentlicht(
                                "unbekannt",
                                TestSzenario.JETZT
                        )
                )
        );

        assertTrue(repository.findeAlle().isEmpty());
    }

    @Test
    void wiederholtesEventErzeugtKeinDuplikat() {

        s.verwaltung.schliesseAbstimmung("admin", "a1");

        s.ergebnis.veroeffentlicheErgebnis("admin", "a1");

        s.events.publiziere(
                new ErgebnisVeroeffentlicht(
                        "a1", TestSzenario.JETZT
                )
        );

        assertEquals(1, repository.findeAlle().size());
    }

    @Test
    void erneutesEventUeberschreibtZeitpunktNicht() {

        s.verwaltung.schliesseAbstimmung("admin", "a1");

        s.ergebnis.veroeffentlicheErgebnis("admin", "a1");

        s.events.publiziere(
                new ErgebnisVeroeffentlicht(
                        "a1",
                        TestSzenario.JETZT.plusSeconds(60)
                )
        );

        var bekanntmachung = repository
                .findeNachAbstimmungId("a1")
                .orElseThrow();

        assertEquals(
                TestSzenario.JETZT,
                bekanntmachung.veroeffentlichtAm()
        );
    }

    @Test
    void unberechtigterBuergerErzeugtKeineBekanntmachung() {

        s.verwaltung.schliesseAbstimmung("admin", "a1");

        assertThrows(
                DomaenenAusnahme.class,
                () -> s.ergebnis.veroeffentlicheErgebnis(
                        "b1", "a1"
                )
        );

        assertTrue(repository.findeAlle().isEmpty());
    }

    @Test
    void bekanntmachungenSindOeffentlichAbrufbar() {

        s.verwaltung.schliesseAbstimmung("admin", "a1");

        s.ergebnis.veroeffentlicheErgebnis("admin", "a1");

        var bekanntmachungen =
                service.ladeBekanntmachungen();

        assertEquals(1, bekanntmachungen.size());

        assertEquals(
                "a1",
                bekanntmachungen.get(0).abstimmungId()
        );
    }

    @Test
    void neuereBekanntmachungenWerdenZuerstAngezeigt() {

        var alt = new Bekanntmachung(
                "a1", TestSzenario.JETZT
        );

        var neu = new Bekanntmachung(
                "a2", TestSzenario.JETZT.plusSeconds(60)
        );

        repository.speichereFallsNichtVorhanden(alt);
        repository.speichereFallsNichtVorhanden(neu);

        assertEquals(
                List.of(neu, alt),
                service.ladeBekanntmachungen()
        );
    }

    @Test
    void zurueckgegebeneListeIstUnveraenderlich() {

        var liste = service.ladeBekanntmachungen();

        assertThrows(
                UnsupportedOperationException.class,
                () -> liste.add(
                        new Bekanntmachung(
                                "a1", TestSzenario.JETZT
                        )
                )
        );
    }
}
