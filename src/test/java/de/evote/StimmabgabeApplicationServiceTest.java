package de.evote;

import de.evote.domain.gemeinsam.DomaenenAusnahme;
import de.evote.domain.ereignisse.StimmeAbgegeben;
import de.evote.domain.nutzerverwaltung.*;
import org.junit.jupiter.api.Test;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;

class StimmabgabeApplicationServiceTest {
    @Test void gueltigeStimmeUndEinEvent() {
        var s = new TestSzenario();
        s.stimmabgabe.stimmeAbgeben("b1", "a1", "ja");
        assertEquals(1L, s.votes.anzahlTeilnahmen("a1"));
        assertEquals(1, s.votes.ladeStimmzettel("a1").size());
        assertEquals("ja", s.votes.ladeStimmzettel("a1").get(0).optionId());
        assertEquals(1L, s.events.ereignisse().stream().filter(e -> e instanceof StimmeAbgegeben).count());
    }
    @Test void doppelteStimmeAbgelehntOhneExtraEvent() {
        var s = new TestSzenario();
        s.stimmabgabe.stimmeAbgeben("b1", "a1", "ja");
        assertThrows(DomaenenAusnahme.class,
            () -> s.stimmabgabe.stimmeAbgeben("b1", "a1", "nein"));
        assertEquals(1L, s.votes.anzahlTeilnahmen("a1"));
        assertEquals(1L, s.events.ereignisse().stream().filter(e -> e instanceof StimmeAbgegeben).count());
    }
    @Test void falscheOptionAbgelehnt() {
        var s = new TestSzenario();
        assertThrows(DomaenenAusnahme.class,
            () -> s.stimmabgabe.stimmeAbgeben("b1", "a1", "vielleicht"));
        assertEquals(0, s.votes.ladeStimmzettel("a1").size());
    }
    @Test void unverifizierterBuergerAbgelehnt() {
        var s = new TestSzenario();
        s.nutzer.registriereBuerger("b2", "b2@evote.example", "1234567890");
        assertThrows(DomaenenAusnahme.class, () -> s.stimmabgabe.stimmeAbgeben("b2", "a1", "ja"));
    }
    @Test void administratorDarfNichtAlsBuergerAbstimmen() {
        var s = new TestSzenario();
        assertThrows(DomaenenAusnahme.class,
            () -> s.stimmabgabe.stimmeAbgeben("admin", "a1", "ja"));
    }
    @Test void nachSchliessungAbgelehnt() {
        var s = new TestSzenario();
        s.verwaltung.schliesseAbstimmung("admin", "a1");
        assertThrows(DomaenenAusnahme.class,
            () -> s.stimmabgabe.stimmeAbgeben("b1", "a1", "ja"));
    }
    @Test void ungueltigerBuergerAbgelehnt() {
        var s = new TestSzenario();
        assertThrows(DomaenenAusnahme.class,
            () -> s.stimmabgabe.stimmeAbgeben("unbekannt", "a1", "ja"));
    }
    @Test void zweiBuergerDuerfenAbstimmen() {
        var s = new TestSzenario(); s.zweiterBuerger();
        s.stimmabgabe.stimmeAbgeben("b1", "a1", "ja");
        s.stimmabgabe.stimmeAbgeben("b2", "a1", "nein");
        assertEquals(2L, s.votes.anzahlTeilnahmen("a1"));
    }
    @Test void gleichzeitigeDoppelstimmeHatGenauEinenErfolg() throws Exception {
        var s = new TestSzenario();
        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger ok = new AtomicInteger();
        try {
            Callable<Void> job = () -> {
                start.await();
                try { s.stimmabgabe.stimmeAbgeben("b1", "a1", "ja"); ok.incrementAndGet(); }
                catch (DomaenenAusnahme erwartet) { }
                return null;
            };
            Future<Void> one = pool.submit(job), two = pool.submit(job);
            start.countDown();
            one.get(5, TimeUnit.SECONDS); two.get(5, TimeUnit.SECONDS);
            assertEquals(1, ok.get());
            assertEquals(1, s.votes.ladeStimmzettel("a1").size());
        } finally { pool.shutdownNow(); }
    }
    @Test void eventHatKeinePersonenOderOptionsId() {
        var s = new TestSzenario();
        s.stimmabgabe.stimmeAbgeben("b1", "a1", "ja");
        StimmeAbgegeben event = (StimmeAbgegeben) s.events.ereignisse().get(1);
        assertEquals("a1", event.abstimmungId());
        assertEquals(2, StimmeAbgegeben.class.getRecordComponents().length);
    }
}
