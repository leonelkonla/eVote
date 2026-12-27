package de.evote;

import de.evote.application.AbstimmungsUebersichtService;
import java.time.Clock;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AbstimmungsUebersichtServiceTest {
    @Test void innerhalbDesZeitraumsAbstimmbar() {
        var s = new TestSzenario();
        var service = new AbstimmungsUebersichtService(s.polls, s.tx, s.clock);
        var eintrag = service.alle().get(0);
        assertEquals("a1", eintrag.id());
        assertEquals("AKTIV", eintrag.status());
        assertTrue(eintrag.abstimmbar());
        assertEquals(2, eintrag.optionen().size());
    }

    @Test void statusAktivAberNachEndeNichtAbstimmbar() {
        var s = new TestSzenario();
        Clock spaeter = Clock.fixed(TestSzenario.JETZT.plusSeconds(3600), ZoneOffset.UTC);
        var service = new AbstimmungsUebersichtService(s.polls, s.tx, spaeter);
        var eintrag = service.alle().get(0);
        assertEquals("AKTIV", eintrag.status());
        assertFalse(eintrag.abstimmbar());
    }

    @Test void eintragIstVomVeraenderlichenAggregatEntkoppelt() {
        var s = new TestSzenario();
        var service = new AbstimmungsUebersichtService(s.polls, s.tx, s.clock);
        var vorher = service.alle().get(0);
        s.verwaltung.schliesseAbstimmung("admin", "a1");
        assertEquals("AKTIV", vorher.status());
        assertEquals("GESCHLOSSEN", service.alle().get(0).status());
    }
}
