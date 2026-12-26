package de.evote;

import de.evote.domain.nutzerverwaltung.EmailAdresse;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EmailAdresseTest {
    @Test void gueltigeEmailWirdAkzeptiert() {
        assertEquals("a.b+c@evote.example", new EmailAdresse("a.b+c@evote.example").wert());
    }
    @Test void emailWirdNormalisiert() {
        assertEquals("test@evote.example", new EmailAdresse("TEST@EVOTE.EXAMPLE").wert());
    }
    @Test void ohneAtAbgelehnt() {
        assertThrows(IllegalArgumentException.class, () -> new EmailAdresse("buerger.example"));
    }
    @Test void ohneDomainPunktAbgelehnt() {
        assertThrows(IllegalArgumentException.class, () -> new EmailAdresse("buerger@localhost"));
    }
    @Test void leerAbgelehnt() {
        assertThrows(IllegalArgumentException.class, () -> new EmailAdresse(""));
    }
    @Test void nullAbgelehnt() {
        assertThrows(IllegalArgumentException.class, () -> new EmailAdresse(null));
    }
    @Test void lokalerDoppelpunktAbgelehnt() {
        assertThrows(IllegalArgumentException.class, () -> new EmailAdresse("a..b@evote.example"));
    }
    @Test void fuehrenderBindestrichInDomainAbgelehnt() {
        assertThrows(IllegalArgumentException.class, () -> new EmailAdresse("a@-evote.example"));
    }
    @Test void leerzeichenAbgelehnt() {
        assertThrows(IllegalArgumentException.class, () -> new EmailAdresse("max muster@evote.example"));
    }
}
