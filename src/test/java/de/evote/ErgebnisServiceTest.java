package de.evote;

import de.evote.domain.gemeinsam.DomaenenAusnahme;
import de.evote.domain.ereignisse.ErgebnisVeroeffentlicht;
import de.evote.domain.stimmabgabe.Stimmzettel;
import de.evote.domain.stimmabgabe.Teilnahme;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ErgebnisServiceTest {
    @Test void vorAbschlussKeineBerechnung() {
        var s = new TestSzenario();
        assertThrows(DomaenenAusnahme.class, () -> s.ergebnis.berechneErgebnis("admin", "a1"));
    }
    @Test void berechnetNullstimmenUndGesamtsumme() {
        var s = new TestSzenario(); s.zweiterBuerger();
        s.stimmabgabe.stimmeAbgeben("b1", "a1", "ja");
        s.stimmabgabe.stimmeAbgeben("b2", "a1", "ja");
        s.verwaltung.schliesseAbstimmung("admin", "a1");
        var r = s.ergebnis.berechneErgebnis("admin", "a1");
        assertEquals(2L, r.gesamtstimmen());
        assertEquals(2L, r.stimmenFuer("ja"));
        assertEquals(0L, r.stimmenFuer("nein"));
        assertFalse(r.veroeffentlicht());
    }
    @Test void nochNichtFreigegebenesErgebnisNichtSichtbar() {
        var s = new TestSzenario();
        s.verwaltung.schliesseAbstimmung("admin", "a1");
        s.ergebnis.berechneErgebnis("admin", "a1");
        assertThrows(DomaenenAusnahme.class, () -> s.ergebnis.ladeErgebnis("a1"));
    }
    @Test void nachFreigabeSichtbarUndEvent() {
        var s = new TestSzenario();
        s.verwaltung.schliesseAbstimmung("admin", "a1");
        s.ergebnis.berechneErgebnis("admin", "a1");
        s.ergebnis.veroeffentlicheErgebnis("admin", "a1");
        assertTrue(s.ergebnis.ladeErgebnis("a1").veroeffentlicht());
        assertEquals(1L, s.events.ereignisse().stream()
            .filter(e -> e instanceof ErgebnisVeroeffentlicht).count());
    }
    @Test void doppeltesVeroeffentlichenAbgelehnt() {
        var s = new TestSzenario();
        s.verwaltung.schliesseAbstimmung("admin", "a1");
        s.ergebnis.berechneErgebnis("admin", "a1");
        s.ergebnis.veroeffentlicheErgebnis("admin", "a1");
        assertThrows(DomaenenAusnahme.class,
            () -> s.ergebnis.veroeffentlicheErgebnis("admin", "a1"));
    }
    @Test void anderePersonDarfNichtBerechnen() {
        var s = new TestSzenario();
        s.verwaltung.schliesseAbstimmung("admin", "a1");
        assertThrows(DomaenenAusnahme.class,
            () -> s.ergebnis.berechneErgebnis("b1", "a1"));
    }
    @Test void falscherStimmzettelWirdNichtGleichMitgezaehlt() {
        var s = new TestSzenario();
        // Infrastructure repository does not validate membership; domain calculation rejects tampering.
        s.votes.speichereAtomar(new Teilnahme("fake", "a1", TestSzenario.JETZT),
                              new Stimmzettel("x", "a1", "unbekannt"));
        s.verwaltung.schliesseAbstimmung("admin", "a1");
        assertThrows(DomaenenAusnahme.class,
            () -> s.ergebnis.berechneErgebnis("admin", "a1"));
    }
}
