package de.evote.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

import de.evote.domain.Abstimmung;
import de.evote.domain.Abstimmungsoption;
import de.evote.domain.Abstimmungszeitraum;

class AbstimmungTest {

    private static final Instant BEGINN = Instant.parse("2026-12-01T00:00:00Z");
    private static final Instant ENDE = Instant.parse("2026-12-31T00:00:00Z");
    private static final Instant IM_ZEITRAUM = Instant.parse("2026-12-15T12:00:00Z");
    private static final Instant NACH_ENDE = Instant.parse("2027-01-01T00:00:00Z");

    private final Abstimmung abstimmung = new Abstimmung("a1", "Neuer Spielplatz",
            "Soll im Stadtpark ein Spielplatz gebaut werden?", new Abstimmungszeitraum(BEGINN, ENDE));

    private void zweiOptionenHinzufuegen() {
        abstimmung.optionHinzufuegen(new Abstimmungsoption("ja", "Ja"));
        abstimmung.optionHinzufuegen(new Abstimmungsoption("nein", "Nein"));
    }

    @Test
    void abstimmungLiefertDatenFuerDieUebersicht() {
        assertEquals("a1", abstimmung.getId());
        assertEquals("Neuer Spielplatz", abstimmung.getTitel());
        assertEquals("Soll im Stadtpark ein Spielplatz gebaut werden?", abstimmung.getBeschreibung());
        assertEquals(ENDE, abstimmung.getZeitraum().getEnde());
    }

    @Test
    void neueAbstimmungIstImEntwurf() {
        assertEquals(Abstimmungsstatus.ENTWURF, abstimmung.getStatus());
    }

    @Test
    void hinzugefuegteOptionenSindSichtbar() {
        zweiOptionenHinzufuegen();

        assertEquals(List.of("ja", "nein"),
                abstimmung.getOptionen().stream().map(Abstimmungsoption::getId).toList());
    }

    @Test
    void optionenKoennenNichtVonAussenVeraendertWerden() {
        zweiOptionenHinzufuegen();
        abstimmung.starten();

        assertThrows(UnsupportedOperationException.class,
                () -> abstimmung.getOptionen().add(new Abstimmungsoption("x", "Hintertür")));
    }

    @Test
    void optionMitVorhandenerIdWirdAbgelehnt() {
        abstimmung.optionHinzufuegen(new Abstimmungsoption("ja", "Ja"));

        assertThrows(IllegalArgumentException.class,
                () -> abstimmung.optionHinzufuegen(new Abstimmungsoption("ja", "Ja, bitte")));
    }

    @Test
    void neueAbstimmungIstNichtAktiv() {
        assertFalse(abstimmung.istAktiv(IM_ZEITRAUM));
    }

    @Test
    void startenMitWenigerAlsZweiOptionenWirdAbgelehnt() {
        abstimmung.optionHinzufuegen(new Abstimmungsoption("ja", "Ja"));

        assertThrows(IllegalStateException.class, abstimmung::starten);
    }

    @Test
    void gestarteteAbstimmungIstImZeitraumAktiv() {
        zweiOptionenHinzufuegen();
        abstimmung.starten();

        assertTrue(abstimmung.istAktiv(IM_ZEITRAUM));
    }

    @Test
    void gestarteteAbstimmungIstAusserhalbDesZeitraumsNichtAktiv() {
        zweiOptionenHinzufuegen();
        abstimmung.starten();

        assertFalse(abstimmung.istAktiv(NACH_ENDE));
    }

    @Test
    void geschlosseneAbstimmungIstNichtAktiv() {
        zweiOptionenHinzufuegen();
        abstimmung.starten();
        abstimmung.schliessen(IM_ZEITRAUM);

        assertFalse(abstimmung.istAktiv(IM_ZEITRAUM));
    }

    @Test
    void schliessenLiefertEventAbstimmungGeschlossen() {
        zweiOptionenHinzufuegen();
        abstimmung.starten();

        AbstimmungGeschlossen event = abstimmung.schliessen(NACH_ENDE);

        assertEquals(new AbstimmungGeschlossen("a1", NACH_ENDE), event);
    }

    @Test
    void schliessenOhneStartWirdAbgelehnt() {
        assertThrows(IllegalStateException.class, () -> abstimmung.schliessen(NACH_ENDE));
    }

    @Test
    void optionHinzufuegenNachStartWirdAbgelehnt() {
        zweiOptionenHinzufuegen();
        abstimmung.starten();

        assertThrows(IllegalStateException.class,
                () -> abstimmung.optionHinzufuegen(new Abstimmungsoption("vielleicht", "Vielleicht")));
    }

    @Test
    void stimmabgabeFuerVorhandeneOptionImZeitraumIstGueltig() {
        zweiOptionenHinzufuegen();
        abstimmung.starten();

        assertTrue(abstimmung.pruefeStimmabgabe("ja", IM_ZEITRAUM));
    }

    @Test
    void stimmabgabeFuerUnbekannteOptionIstUngueltig() {
        zweiOptionenHinzufuegen();
        abstimmung.starten();

        assertFalse(abstimmung.pruefeStimmabgabe("vielleicht", IM_ZEITRAUM));
    }

    @Test
    void stimmabgabeVorDemStartIstUngueltig() {
        zweiOptionenHinzufuegen();

        assertFalse(abstimmung.pruefeStimmabgabe("ja", IM_ZEITRAUM));
    }

    @Test
    void stimmabgabeNachDemEndeIstUngueltig() {
        zweiOptionenHinzufuegen();
        abstimmung.starten();

        assertFalse(abstimmung.pruefeStimmabgabe("ja", NACH_ENDE));
    }
}
