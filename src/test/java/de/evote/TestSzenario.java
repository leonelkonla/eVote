package de.evote;

import de.evote.application.*;
import de.evote.domain.abstimmungsverwaltung.*;
import de.evote.domain.ergebnisauswertung.*;
import de.evote.domain.nutzerverwaltung.*;
import de.evote.infrastructure.*;
import java.time.*;

/** Fixed clock and isolated repositories per test. */
final class TestSzenario {
    static final Instant JETZT = Instant.parse("2026-11-02T12:00:00Z");
    final Clock clock = Clock.fixed(JETZT, ZoneOffset.UTC);
    final InMemoryTransaktionsGrenze tx = new InMemoryTransaktionsGrenze();
    final InMemoryEventPublisher events = new InMemoryEventPublisher();
    final InMemoryNutzerRepository users = new InMemoryNutzerRepository();
    final InMemoryAbstimmungRepository polls = new InMemoryAbstimmungRepository();
    final InMemoryStimmabgabeRepository votes = new InMemoryStimmabgabeRepository();
    final InMemoryErgebnisRepository results = new InMemoryErgebnisRepository();
    final PasswortHashDienst hashes = new PasswortHashDienst() {
        @Override public String hash(String passwort) { return "test-only-hash:" + passwort; }
        @Override public boolean stimmtUeberein(String p, String gespeichert) {
            return ("test-only-hash:" + p).equals(gespeichert);
        }
    };
    final NutzerService nutzer = new NutzerService(users, hashes, tx);
    final AbstimmungService verwaltung = new AbstimmungService(users, polls, tx, events, clock);
    final StimmabgabeApplicationService stimmabgabe = new StimmabgabeApplicationService(
            users, polls, votes, tx, events, clock);
    final ErgebnisService ergebnis = new ErgebnisService(users, polls, votes, results,
            new ErgebnisBerechnungsService(), tx, events, clock);

    TestSzenario() {
        users.speichere(new Administrator("admin", new EmailAdresse("admin@evote.example"), "hash"));
        nutzer.registriereBuerger("b1", "b1@evote.example", "1234567890");
        nutzer.bestaetigeEmailNachVerifikation("b1");
        verwaltung.erstelleAbstimmung("admin", "a1", "Bürgerbefragung", "Beschreibung");
        verwaltung.zeitraumFestlegen("admin", "a1",
            new Abstimmungszeitraum(JETZT.minusSeconds(3600), JETZT.plusSeconds(3600)));
        verwaltung.optionHinzufuegen("admin", "a1", new Abstimmungsoption("ja", "Ja"));
        verwaltung.optionHinzufuegen("admin", "a1", new Abstimmungsoption("nein", "Nein"));
        verwaltung.starteAbstimmung("admin", "a1");
    }
    void zweiterBuerger() {
        nutzer.registriereBuerger("b2", "b2@evote.example", "1234567890");
        nutzer.bestaetigeEmailNachVerifikation("b2");
    }
}
