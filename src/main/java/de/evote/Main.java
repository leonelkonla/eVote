
package de.evote;

import de.evote.application.*;
import de.evote.application.eventhandler.*;
import de.evote.domain.abstimmungsverwaltung.*;
import de.evote.domain.ereignisse.AbstimmungGeschlossen;
import de.evote.domain.ereignisse.ErgebnisVeroeffentlicht;
import de.evote.domain.ergebnisauswertung.*;
import de.evote.domain.nutzerverwaltung.*;
import de.evote.infrastructure.*;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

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

        var bekanntmachungen =
                new InMemoryBekanntmachungRepository();

        var hash = new Pbkdf2PasswortHashDienst();

        users.speichere(new Administrator(
                "admin-1",
                new EmailAdresse("admin@evote.example"),
                hash.hash("DemoPasswort123!")
        ));

        var nutzer = new NutzerService(users, hash, tx);

        var abstimmungen = new AbstimmungService(
                users, polls, tx, events, clock
        );

        var stimmabgabe =
                new StimmabgabeApplicationService(
                        users, polls, votes,
                        tx, events, clock
                );

        var auswertung = new ErgebnisService(
                users, polls, votes, results,
                new ErgebnisBerechnungsService(),
                tx, events, clock
        );

        var bekanntmachungService =
                new BekanntmachungService(
                        auswertung, bekanntmachungen, tx
                );

        // Event-Handler registrieren
        events.registriere(
                AbstimmungGeschlossen.class,
                new AbstimmungGeschlossenHandler(auswertung)
        );

        events.registriere(
                ErgebnisVeroeffentlicht.class,
                new ErgebnisVeroeffentlichtHandler(
                        bekanntmachungService
                )
        );

        // Bürger registrieren
        nutzer.registriereBuerger(
                "b-1",
                "buerger@evote.example",
                "DemoPasswort123!"
        );

        nutzer.bestaetigeEmailNachVerifikation("b-1");

        // Abstimmung erstellen
        abstimmungen.erstelleAbstimmung(
                "admin-1",
                "ab-1",
                "Neuer Stadtpark",
                "Bürgerbefragung"
        );

        Instant jetzt = clock.instant();

        abstimmungen.zeitraumFestlegen(
                "admin-1",
                "ab-1",
                new Abstimmungszeitraum(
                        jetzt.minus(Duration.ofHours(1)),
                        jetzt.plus(Duration.ofHours(2))
                )
        );

        abstimmungen.optionHinzufuegen(
                "admin-1",
                "ab-1",
                new Abstimmungsoption("ja", "Ja")
        );

        abstimmungen.optionHinzufuegen(
                "admin-1",
                "ab-1",
                new Abstimmungsoption("nein", "Nein")
        );

        abstimmungen.starteAbstimmung(
                "admin-1", "ab-1"
        );

        stimmabgabe.stimmeAbgeben(
                "b-1", "ab-1", "ja"
        );

        // Geschäftsprozess 1:
        // Schließen löst automatisch die Berechnung aus.
        abstimmungen.schliesseAbstimmung(
                "admin-1", "ab-1"
        );

        var intern = results
                .findeNachAbstimmungId("ab-1")
                .orElseThrow();

        System.out.println(
                "Ergebnis automatisch berechnet: "
                + intern.gesamtstimmen() + " Stimme(n)"
        );

        System.out.println(
                "Ergebnis veröffentlicht: "
                + intern.veroeffentlicht()
        );

        // Geschäftsprozess 2:
        // Veröffentlichung löst Bekanntmachung aus.
        auswertung.veroeffentlicheErgebnis(
                "admin-1", "ab-1"
        );

        Abstimmungsergebnis ergebnis =
                auswertung.ladeErgebnis("ab-1");

        System.out.println(
                "eVote Demo: Gesamtstimmen="
                + ergebnis.gesamtstimmen()
                + ", Ja=" + ergebnis.stimmenFuer("ja")
                + ", Domain-Events="
                + events.ereignisse().size()
        );

        System.out.println(
                "Bekanntmachungen: "
                + bekanntmachungService
                        .ladeBekanntmachungen().size()
        );
    }
}
