
package de.evote.ui;

import de.evote.application.*;
import de.evote.application.eventhandler.*;
import de.evote.domain.abstimmungsverwaltung.*;
import de.evote.domain.ereignisse.AbstimmungGeschlossen;
import de.evote.domain.ereignisse.ErgebnisVeroeffentlicht;
import de.evote.domain.ergebnisauswertung.ErgebnisBerechnungsService;
import de.evote.domain.nutzerverwaltung.*;
import de.evote.infrastructure.*;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

/** Local demonstration, not for untrusted networks. */
public final class WebMain {

    private WebMain() { }

    public static void main(String[] args) throws Exception {

        Clock clock = Clock.systemUTC();

        // Infrastruktur
        var tx = new InMemoryTransaktionsGrenze();
        var events = new InMemoryEventPublisher();

        var users = new InMemoryNutzerRepository();
        var polls = new InMemoryAbstimmungRepository();
        var votes = new InMemoryStimmabgabeRepository();
        var results = new InMemoryErgebnisRepository();

        var bekanntmachungen =
                new InMemoryBekanntmachungRepository();

        var hash = new Pbkdf2PasswortHashDienst();

        // Application Services
        var nutzer = new NutzerService(users, hash, tx);

        var verwaltung = new AbstimmungService(
                users, polls, tx, events, clock
        );

        var stimmabgabe = new StimmabgabeApplicationService(
                users, polls, votes, tx, events, clock
        );

        var ergebnisse = new ErgebnisService(
                users, polls, votes, results,
                new ErgebnisBerechnungsService(),
                tx, events, clock
        );

        var bekanntmachungService = new BekanntmachungService(
                ergebnisse, bekanntmachungen, tx
        );

        var uebersicht = new AbstimmungsUebersichtService(
                polls, tx, clock
        );

        // Registrierung der Domain-Event-Handler
        events.registriere(
                AbstimmungGeschlossen.class,
                new AbstimmungGeschlossenHandler(ergebnisse)
        );

        events.registriere(
                ErgebnisVeroeffentlicht.class,
                new ErgebnisVeroeffentlichtHandler(
                        bekanntmachungService
                )
        );

        // Demo-Nutzer
        String demoPasswort = "DemoPasswort123!";

        users.speichere(new Administrator(
                "admin-demo",
                new EmailAdresse("admin@evote.example"),
                hash.hash(demoPasswort)
        ));

        nutzer.registriereBuerger(
                "buerger-demo",
                "buerger@evote.example",
                demoPasswort
        );

        nutzer.bestaetigeEmailNachVerifikation(
                "buerger-demo"
        );

        // Demo-Abstimmung
        Instant jetzt = clock.instant();

        verwaltung.erstelleAbstimmung(
                "admin-demo",
                "stadtpark",
                "Neuer Stadtpark",
                "Soll die Stadt einen neuen Park finanzieren?"
        );

        verwaltung.zeitraumFestlegen(
                "admin-demo",
                "stadtpark",
                new Abstimmungszeitraum(
                        jetzt.minus(Duration.ofHours(1)),
                        jetzt.plus(Duration.ofDays(1))
                )
        );

        verwaltung.optionHinzufuegen(
                "admin-demo",
                "stadtpark",
                new Abstimmungsoption("ja", "Ja")
        );

        verwaltung.optionHinzufuegen(
                "admin-demo",
                "stadtpark",
                new Abstimmungsoption("nein", "Nein")
        );

        verwaltung.starteAbstimmung(
                "admin-demo", "stadtpark"
        );

        // Webserver starten
        int port = args.length == 0
                ? 8080
                : Integer.parseInt(args[0]);

        EVoteWebServer server = new EVoteWebServer(
                port,
                nutzer,
                users,
                uebersicht,
                verwaltung,
                stimmabgabe,
                ergebnisse,
                bekanntmachungService,
                clock
        );

        Runtime.getRuntime().addShutdownHook(
                new Thread(server::close)
        );

        server.start();

        System.out.println(
                "eVote Web-Demo: http://127.0.0.1:"
                + server.port()
        );

        System.out.println(
                "Domain-Event-Handler registriert: 2"
        );

        System.out.println(
                "Demo Bürger: buerger@evote.example / "
                + demoPasswort
        );

        System.out.println(
                "Demo Admin: admin@evote.example / "
                + demoPasswort
        );
    }
}
