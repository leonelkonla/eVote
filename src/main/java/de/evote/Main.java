package de.evote;

import de.evote.application.*;
import de.evote.domain.abstimmungsverwaltung.*;
import de.evote.domain.ergebnisauswertung.*;
import de.evote.domain.nutzerverwaltung.*;
import de.evote.infrastructure.*;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

/** Executable backend showcase; no real authentication session or UI. */
public final class Main {
    private Main() { }
    public static void main(String[] args) {
        Clock clock = Clock.systemUTC();
        var tx = new InMemoryTransaktionsGrenze();
        var events = new InMemoryEventPublisher();
        var users = new InMemoryNutzerRepository();
        var polls = new InMemoryAbstimmungRepository();
        var votes = new InMemoryStimmabgabeRepository();
        var results = new InMemoryErgebnisRepository();
        var hash = new Pbkdf2PasswortHashDienst();

        users.speichere(new Administrator("admin-1", new EmailAdresse("admin@evote.example"),
                                       hash.hash("DemoPasswort123!")));
        var nutzer = new NutzerService(users, hash, tx);
        var abstimmungen = new AbstimmungService(users, polls, tx, events, clock);
        var stimmabgabe = new StimmabgabeApplicationService(users, polls, votes, tx, events, clock);
        var auswertung = new ErgebnisService(users, polls, votes, results,
                                  new ErgebnisBerechnungsService(), tx, events, clock);
        nutzer.registriereBuerger("b-1", "buerger@evote.example", "DemoPasswort123!");
        nutzer.bestaetigeEmailNachVerifikation("b-1"); // simulated trusted confirmation
        abstimmungen.erstelleAbstimmung("admin-1", "ab-1", "Neuer Stadtpark", "Bürgerbefragung");
        Instant jetzt = clock.instant();
        abstimmungen.zeitraumFestlegen("admin-1", "ab-1",
            new Abstimmungszeitraum(jeztDavor(jetzt), jetzt.plus(Duration.ofHours(2))));
        abstimmungen.optionHinzufuegen("admin-1", "ab-1", new Abstimmungsoption("ja", "Ja"));
        abstimmungen.optionHinzufuegen("admin-1", "ab-1", new Abstimmungsoption("nein", "Nein"));
        abstimmungen.starteAbstimmung("admin-1", "ab-1");
        stimmabgabe.stimmeAbgeben("b-1", "ab-1", "ja");
        abstimmungen.schliesseAbstimmung("admin-1", "ab-1");
        auswertung.berechneErgebnis("admin-1", "ab-1");
        auswertung.veroeffentlicheErgebnis("admin-1", "ab-1");
        Abstimmungsergebnis ergebnis = auswertung.ladeErgebnis("ab-1");
        System.out.println("eVote Demo: Gesamtstimmen=" + ergebnis.gesamtstimmen()
            + ", Ja=" + ergebnis.stimmenFuer("ja")
            + ", Domain-Events=" + events.ereignisse().size());
    }
    private static Instant jeztDavor(Instant jetzt) { return jetzt.minus(Duration.ofHours(1)); }
}

