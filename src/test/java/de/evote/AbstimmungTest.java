package de.evote;

import de.evote.domain.abstimmungsverwaltung.*;
import de.evote.domain.gemeinsam.DomaenenAusnahme;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AbstimmungTest {
    private Abstimmung neu() {
        return new Abstimmung("a1", "admin", "Stadtpark", "Bürgerbefragung");
    }
    @Test void neuerEntwurfHatKeinenZeitraumUndKeineOptionen() {
        Abstimmung a = neu();
        assertEquals(Abstimmungsstatus.ENTWURF, a.status());
        assertTrue(a.optionen().isEmpty());
    }
    @Test void startOhneOptionenUndZeitraumScheitert() {
        assertThrows(DomaenenAusnahme.class, () -> neu().starten(TestSzenario.JETZT));
    }
    @Test void startMitNurEinerOptionScheitert() {
        Abstimmung a = neu();
        a.zeitraumFestlegen(new Abstimmungszeitraum(TestSzenario.JETZT.minusSeconds(1),
                                                    TestSzenario.JETZT.plusSeconds(1)));
        a.optionHinzufuegen(new Abstimmungsoption("ja", "Ja"));
        assertThrows(DomaenenAusnahme.class, () -> a.starten(TestSzenario.JETZT));
    }
    @Test void startMitZweiOptionenFunktioniert() {
        Abstimmung a = vorbereitet();
        a.starten(TestSzenario.JETZT);
        assertEquals(Abstimmungsstatus.AKTIV, a.status());
    }
    @Test void doppelteOptionsIdAbgelehnt() {
        Abstimmung a = neu();
        a.optionHinzufuegen(new Abstimmungsoption("ja", "Ja"));
        assertThrows(DomaenenAusnahme.class,
            () -> a.optionHinzufuegen(new Abstimmungsoption("ja", "Andere")));
    }
    @Test void doppelterOptionsTextAbgelehnt() {
        Abstimmung a = neu();
        a.optionHinzufuegen(new Abstimmungsoption("ja", "Ja"));
        assertThrows(DomaenenAusnahme.class,
            () -> a.optionHinzufuegen(new Abstimmungsoption("j2", "ja")));
    }
    @Test void nachStartKeineNeueOption() {
        Abstimmung a = vorbereitet();
        a.starten(TestSzenario.JETZT);
        assertThrows(DomaenenAusnahme.class,
            () -> a.optionHinzufuegen(new Abstimmungsoption("d", "Vielleicht")));
    }
    @Test void nachStartKeineZeitAenderung() {
        Abstimmung a = vorbereitet();
        a.starten(TestSzenario.JETZT);
        assertThrows(DomaenenAusnahme.class,
            () -> a.zeitraumFestlegen(new Abstimmungszeitraum(TestSzenario.JETZT,
                    TestSzenario.JETZT.plusSeconds(1))));
    }
    @Test void erneuterStartUngueltig() {
        Abstimmung a = vorbereitet(); a.starten(TestSzenario.JETZT);
        assertThrows(DomaenenAusnahme.class, () -> a.starten(TestSzenario.JETZT));
    }
    @Test void optionAusAndererAbstimmungUngueltig() {
        Abstimmung a = vorbereitet(); a.starten(TestSzenario.JETZT);
        assertThrows(DomaenenAusnahme.class, () -> a.pruefeStimmabgabe("falsch", TestSzenario.JETZT));
    }
    @Test void startNachFristUngueltig() {
        Abstimmung a = vorbereitet();
        assertThrows(DomaenenAusnahme.class,
            () -> a.starten(TestSzenario.JETZT.plusSeconds(3600)));
    }
    @Test void geschlossenLehntStimmenAb() {
        Abstimmung a = vorbereitet(); a.starten(TestSzenario.JETZT); a.schliessen();
        assertEquals(Abstimmungsstatus.GESCHLOSSEN, a.status());
        assertThrows(DomaenenAusnahme.class, () -> a.pruefeStimmabgabe("ja", TestSzenario.JETZT));
    }
    @Test void nurAktivKannSchliessen() {
        assertThrows(DomaenenAusnahme.class, () -> neu().schliessen());
    }
    private Abstimmung vorbereitet() {
        Abstimmung a = neu();
        a.zeitraumFestlegen(new Abstimmungszeitraum(
            TestSzenario.JETZT.minusSeconds(3600), TestSzenario.JETZT.plusSeconds(3600)));
        a.optionHinzufuegen(new Abstimmungsoption("ja", "Ja"));
        a.optionHinzufuegen(new Abstimmungsoption("nein", "Nein"));
        return a;
    }
}
