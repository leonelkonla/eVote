package de.evote;

import de.evote.domain.ereignisse.*;
import de.evote.domain.gemeinsam.DomaenenAusnahme;
import de.evote.domain.abstimmungsverwaltung.Abstimmungsoption;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EndToEndTest {
    @Test void vollstaendigerProzessMitVierEvents() {
        var s = new TestSzenario();
        s.stimmabgabe.stimmeAbgeben("b1", "a1", "ja");
        s.verwaltung.schliesseAbstimmung("admin", "a1");
        s.ergebnis.berechneErgebnis("admin", "a1");
        s.ergebnis.veroeffentlicheErgebnis("admin", "a1");
        assertEquals(1L, s.ergebnis.ladeErgebnis("a1").gesamtstimmen());
        assertEquals(4, s.events.ereignisse().size());
        assertTrue(s.events.ereignisse().get(0) instanceof AbstimmungGestartet);
        assertTrue(s.events.ereignisse().get(1) instanceof StimmeAbgegeben);
        assertTrue(s.events.ereignisse().get(2) instanceof AbstimmungGeschlossen);
        assertTrue(s.events.ereignisse().get(3) instanceof ErgebnisVeroeffentlicht);
    }
    @Test void unberechtigterAdminKannNichtAendern() {
        var s = new TestSzenario();
        assertThrows(DomaenenAusnahme.class,
            () -> s.verwaltung.optionHinzufuegen("b1", "a1",
                    new Abstimmungsoption("x", "Unberechtigt")));
    }
    @Test void keineErgebnisFreigabeOhneBerechnung() {
        var s = new TestSzenario();
        s.verwaltung.schliesseAbstimmung("admin", "a1");
        assertThrows(DomaenenAusnahme.class,
            () -> s.ergebnis.veroeffentlicheErgebnis("admin", "a1"));
        assertEquals(2, s.events.ereignisse().size());
    }
}
