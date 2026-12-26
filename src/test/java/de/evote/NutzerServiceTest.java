package de.evote;

import de.evote.domain.gemeinsam.DomaenenAusnahme;
import de.evote.domain.nutzerverwaltung.*;
import de.evote.infrastructure.Pbkdf2PasswortHashDienst;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NutzerServiceTest {
    @Test void registrierungBeginntUnverifiziert() {
        var s = new TestSzenario();
        var b = s.nutzer.registriereBuerger("b2", "b2@evote.example", "1234567890");
        assertFalse(b.istEmailVerifiziert());
    }
    @Test void doppelteEmailAuchBeiGrossschreibungAbgelehnt() {
        var s = new TestSzenario();
        assertThrows(DomaenenAusnahme.class,
            () -> s.nutzer.registriereBuerger("anders", "B1@EVOTE.EXAMPLE", "1234567890"));
    }
    @Test void anmeldungMitKorrektEingegebenemPasswort() {
        var s = new TestSzenario();
        assertEquals("b1", s.nutzer.authentifiziere("b1@evote.example", "1234567890"));
        assertThrows(DomaenenAusnahme.class,
            () -> s.nutzer.authentifiziere("b1@evote.example", "falsch"));
    }
    @Test void passwortWirdGesalzenUndGeprueft() {
        var service = new Pbkdf2PasswortHashDienst();
        String a = service.hash("GeheimesPasswort1!");
        String b = service.hash("GeheimesPasswort1!");
        assertFalse(a.equals(b));
        assertTrue(service.stimmtUeberein("GeheimesPasswort1!", a));
        assertFalse(service.stimmtUeberein("GeheimesPasswortFalsch", a));
    }
    @Test void doppelteNutzerIdMitAndererEmailWirdAbgelehnt() {
        var s = new TestSzenario();
        assertThrows(DomaenenAusnahme.class,
            () -> s.nutzer.registriereBuerger("b1", "andere@evote.example", "1234567890"));
    }
}
