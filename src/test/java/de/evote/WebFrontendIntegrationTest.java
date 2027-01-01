
package de.evote;

import de.evote.application.AbstimmungsUebersichtService;
import de.evote.application.BekanntmachungService;
import de.evote.application.eventhandler.AbstimmungGeschlossenHandler;
import de.evote.application.eventhandler.ErgebnisVeroeffentlichtHandler;

import de.evote.domain.ereignisse.AbstimmungGeschlossen;
import de.evote.domain.ereignisse.ErgebnisVeroeffentlicht;

import de.evote.domain.nutzerverwaltung.Administrator;
import de.evote.domain.nutzerverwaltung.EmailAdresse;

import de.evote.infrastructure.InMemoryBekanntmachungRepository;
import de.evote.ui.EVoteWebServer;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WebFrontendIntegrationTest {

    private static final HttpClient HTTP =
            HttpClient.newHttpClient();

    private record Antwort(int status, String body) { }

    private static EVoteWebServer server(TestSzenario s)
            throws Exception {

        var repository =
                new InMemoryBekanntmachungRepository();

        var bekanntmachungService =
                new BekanntmachungService(
                        s.ergebnis,
                        repository,
                        s.tx
                );

        s.events.registriere(
                AbstimmungGeschlossen.class,
                new AbstimmungGeschlossenHandler(
                        s.ergebnis
                )
        );

        s.events.registriere(
                ErgebnisVeroeffentlicht.class,
                new ErgebnisVeroeffentlichtHandler(
                        bekanntmachungService
                )
        );

        var server = new EVoteWebServer(
                0,
                s.nutzer,
                s.users,
                new AbstimmungsUebersichtService(
                        s.polls, s.tx, s.clock
                ),
                s.verwaltung,
                s.stimmabgabe,
                s.ergebnis,
                bekanntmachungService,
                s.clock
        );

        server.start();

        return server;
    }

    private static Antwort anfrage(
            int port,
            String pfad,
            Map<String, String> daten,
            String token) throws Exception {

        var req = HttpRequest.newBuilder(
                URI.create(
                        "http://127.0.0.1:"
                        + port + pfad
                )
        );

        if (token != null) {
            req.header(
                    "Authorization",
                    "Bearer " + token
            );
        }

        if (daten == null) {

            req.GET();

        } else {

            String body = daten.entrySet().stream()
                    .map(e -> URLEncoder.encode(
                            e.getKey(),
                            StandardCharsets.UTF_8
                    ) + "=" + URLEncoder.encode(
                            e.getValue(),
                            StandardCharsets.UTF_8
                    ))
                    .collect(Collectors.joining("&"));

            req.header(
                    "Content-Type",
                    "application/x-www-form-urlencoded"
            ).POST(
                    HttpRequest.BodyPublishers
                            .ofString(body)
            );
        }

        HttpResponse<String> response = HTTP.send(
                req.build(),
                HttpResponse.BodyHandlers.ofString()
        );

        return new Antwort(
                response.statusCode(),
                response.body()
        );
    }

    private static String token(Antwort login) {

        assertEquals(200, login.status());

        var m = Pattern.compile(
                "\\\"token\\\":\\\"([^\\\"]+)\\\""
        ).matcher(login.body());

        assertTrue(
                m.find(),
                "Login sollte ein Sitzungs-Token liefern"
        );

        return m.group(1);
    }

    private static String adminLogin(
            TestSzenario s,
            int port) throws Exception {

        s.users.speichere(new Administrator(
                "admin",
                new EmailAdresse("admin@evote.example"),
                "test-only-hash:meinpasswort"
        ));

        return token(anfrage(
                port,
                "/api/login",
                Map.of(
                        "email", "admin@evote.example",
                        "passwort", "meinpasswort"
                ),
                null
        ));
    }

    private static String buergerLogin(int port)
            throws Exception {

        return token(anfrage(
                port,
                "/api/login",
                Map.of(
                        "email", "b1@evote.example",
                        "passwort", "1234567890"
                ),
                null
        ));
    }

    @Test
    void ohneLoginKeineStimmeUndNachLoginNurEine()
            throws Exception {

        var s = new TestSzenario();

        try (var web = server(s)) {

            int port = web.port();

            var wahl = Map.of(
                    "abstimmungId", "a1",
                    "optionId", "ja"
            );

            assertEquals(403,
                    anfrage(port, "/api/stimmen",
                            wahl, null).status());

            String sitzung = buergerLogin(port);

            assertEquals(200,
                    anfrage(port, "/api/stimmen",
                            wahl, sitzung).status());

            assertEquals(400,
                    anfrage(port, "/api/stimmen",
                            wahl, sitzung).status());

            assertEquals(
                    1L, s.votes.anzahlTeilnahmen("a1")
            );
        }
    }

    @Test
    void ergebnisNichtVorFreigabeSichtbar()
            throws Exception {

        var s = new TestSzenario();

        try (var web = server(s)) {

            int port = web.port();

            String ergebnisPfad =
                    "/api/ergebnisse?abstimmungId=a1";

            assertEquals(400,
                    anfrage(port, ergebnisPfad,
                            null, null).status());

            String adminToken = adminLogin(s, port);

            assertEquals(200,
                    anfrage(
                            port,
                            "/api/admin/schliessen",
                            Map.of("abstimmungId", "a1"),
                            adminToken
                    ).status());

            // Ergebnis automatisch berechnet.
            var intern = s.results
                    .findeNachAbstimmungId("a1")
                    .orElseThrow();

            assertFalse(intern.veroeffentlicht());

            // Noch nicht öffentlich zugänglich.
            assertEquals(400,
                    anfrage(port, ergebnisPfad,
                            null, null).status());

            // Separate Veröffentlichung.
            assertEquals(200,
                    anfrage(
                            port,
                            "/api/admin/veroeffentlichen",
                            Map.of("abstimmungId", "a1"),
                            adminToken
                    ).status());

            assertEquals(200,
                    anfrage(port, ergebnisPfad,
                            null, null).status());
        }
    }

    @Test
    void buergerKannNichtAufAdminFunktionenZugreifen()
            throws Exception {

        var s = new TestSzenario();

        try (var web = server(s)) {

            int port = web.port();

            String buergerToken = buergerLogin(port);

            assertEquals(403,
                    anfrage(
                            port,
                            "/api/admin/schliessen",
                            Map.of("abstimmungId", "a1"),
                            buergerToken
                    ).status());

            assertEquals(
                    "AKTIV",
                    s.polls.findeNachId("a1")
                            .orElseThrow().status().name()
            );
        }
    }

    @Test
    void bekanntmachungErstNachVeroeffentlichung()
            throws Exception {

        var s = new TestSzenario();

        try (var web = server(s)) {

            int port = web.port();
            String adminToken = adminLogin(s, port);

            var vorher = anfrage(
                    port,
                    "/api/bekanntmachungen",
                    null, null
            );

            assertEquals(200, vorher.status());
            assertEquals("[]", vorher.body());

            assertEquals(200, anfrage(
                    port,
                    "/api/admin/schliessen",
                    Map.of("abstimmungId", "a1"),
                    adminToken
            ).status());

            assertEquals("[]", anfrage(
                    port,
                    "/api/bekanntmachungen",
                    null, null
            ).body());

            assertEquals(200, anfrage(
                    port,
                    "/api/admin/veroeffentlichen",
                    Map.of("abstimmungId", "a1"),
                    adminToken
            ).status());

            var nachher = anfrage(
                    port,
                    "/api/bekanntmachungen",
                    null, null
            );

            assertEquals(200, nachher.status());

            assertEquals(
                    "[{\"abstimmungId\":\"a1\","
                    + "\"veroeffentlichtAm\":\""
                    + TestSzenario.JETZT
                    + "\"}]",
                    nachher.body()
            );
        }
    }

    @Test
    void buergerKannErgebnisNichtVeroeffentlichen()
            throws Exception {

        var s = new TestSzenario();

        try (var web = server(s)) {

            int port = web.port();

            String adminToken = adminLogin(s, port);
            String buergerToken = buergerLogin(port);

            assertEquals(200, anfrage(
                    port,
                    "/api/admin/schliessen",
                    Map.of("abstimmungId", "a1"),
                    adminToken
            ).status());

            assertEquals(403, anfrage(
                    port,
                    "/api/admin/veroeffentlichen",
                    Map.of("abstimmungId", "a1"),
                    buergerToken
            ).status());

            assertFalse(
                    s.results.findeNachAbstimmungId("a1")
                            .orElseThrow().veroeffentlicht()
            );

            assertEquals("[]", anfrage(
                    port,
                    "/api/bekanntmachungen",
                    null, null
            ).body());
        }
    }

    @Test
    void doppelteVeroeffentlichungErzeugtKeinDuplikat()
            throws Exception {

        var s = new TestSzenario();

        try (var web = server(s)) {

            int port = web.port();
            String adminToken = adminLogin(s, port);

            var daten = Map.of("abstimmungId", "a1");

            assertEquals(200, anfrage(
                    port,
                    "/api/admin/schliessen",
                    daten,
                    adminToken
            ).status());

            assertEquals(200, anfrage(
                    port,
                    "/api/admin/veroeffentlichen",
                    daten,
                    adminToken
            ).status());

            String vorher = anfrage(
                    port,
                    "/api/bekanntmachungen",
                    null, null
            ).body();

            assertEquals(400, anfrage(
                    port,
                    "/api/admin/veroeffentlichen",
                    daten,
                    adminToken
            ).status());

            String nachher = anfrage(
                    port,
                    "/api/bekanntmachungen",
                    null, null
            ).body();

            assertEquals(vorher, nachher);
        }
    }

    @Test
    void aktiveAbstimmungKannNichtVeroeffentlichtWerden()
            throws Exception {

        var s = new TestSzenario();

        try (var web = server(s)) {

            int port = web.port();
            String adminToken = adminLogin(s, port);

            assertEquals(400, anfrage(
                    port,
                    "/api/admin/veroeffentlichen",
                    Map.of("abstimmungId", "a1"),
                    adminToken
            ).status());

            assertEquals("[]", anfrage(
                    port,
                    "/api/bekanntmachungen",
                    null, null
            ).body());

            assertTrue(
                    s.results.findeNachAbstimmungId("a1")
                            .isEmpty()
            );
        }
    }

    @Test
    void ohneLoginKeineVeroeffentlichung()
            throws Exception {

        var s = new TestSzenario();

        try (var web = server(s)) {

            int port = web.port();

            assertEquals(403, anfrage(
                    port,
                    "/api/admin/veroeffentlichen",
                    Map.of("abstimmungId", "a1"),
                    null
            ).status());
        }
    }
}
