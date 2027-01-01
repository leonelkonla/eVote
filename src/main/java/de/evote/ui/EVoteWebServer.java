package de.evote.ui;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import de.evote.application.*;
import de.evote.domain.abstimmungsverwaltung.*;
import de.evote.domain.ergebnisauswertung.Abstimmungsergebnis;
import de.evote.domain.gemeinsam.DomaenenAusnahme;
import de.evote.domain.nutzerverwaltung.*;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Local demo adapter. Never bind to a public interface: no TLS or production identity verification. */
public final class EVoteWebServer implements AutoCloseable {
    private record Sitzung(String nutzerId, Instant gueltigBis) { }
    private final HttpServer server;
    private final ExecutorService threads = Executors.newFixedThreadPool(4);
    private final SecureRandom zufall = new SecureRandom();
    private final Map<String, Sitzung> sitzungen = new ConcurrentHashMap<>();
    private final NutzerService anmeldung;
    private final NutzerRepository nutzer;
    private final AbstimmungsServiceAdapter adapter;
    private final Clock clock;

    /** Keeps routing separate from DDD application orchestration and readonly DTOs. 
     * Neue anpassungen aus Übungsblatt 6, 01.01.2027
     * 
     * */
	private record AbstimmungsServiceAdapter(
	        AbstimmungsUebersichtService uebersicht,
	        AbstimmungService verwaltung,
	        StimmabgabeApplicationService stimmen,
	        ErgebnisService ergebnisse,
	        BekanntmachungService bekanntmachungen) { }



	public EVoteWebServer(
	        int port,
	        NutzerService anmeldung,
	        NutzerRepository nutzer,
	        AbstimmungsUebersichtService uebersicht,
	        AbstimmungService verwaltung,
	        StimmabgabeApplicationService stimmen,
	        ErgebnisService ergebnisse,
	        BekanntmachungService bekanntmachungen,
	        Clock clock) throws IOException {
	
	    this.anmeldung = Objects.requireNonNull(anmeldung);
	    this.nutzer = Objects.requireNonNull(nutzer);
	
	    this.adapter = new AbstimmungsServiceAdapter(
	            uebersicht,
	            verwaltung,
	            stimmen,
	            ergebnisse,
	            Objects.requireNonNull(bekanntmachungen)
	    );
	
	    this.clock = Objects.requireNonNull(clock);
	
	    server = HttpServer.create(
	            new InetSocketAddress(
	                    InetAddress.getLoopbackAddress(),
	                    port
	            ),
	            0
	    );
	
	    server.createContext("/", this::bearbeite);
	    server.setExecutor(threads);
	}


    public void start() { server.start(); }
    public int port() { return server.getAddress().getPort(); }
    @Override public void close() { server.stop(0); threads.shutdownNow(); }

    private void bearbeite(HttpExchange x) throws IOException {
        try {
            String pfad = x.getRequestURI().getPath();
            String methode = x.getRequestMethod();
            if (pfad.equals("/") && methode.equals("GET")) { startseite(x); return; }
            if (pfad.equals("/api/login") && methode.equals("POST")) { login(x); return; }
            if (pfad.equals("/api/abstimmungen") && methode.equals("GET")) { uebersicht(x); return; }
            if (pfad.equals("/api/stimmen") && methode.equals("POST")) { abstimmen(x); return; }
            if (pfad.equals("/api/ergebnisse") && methode.equals("GET")) { ergebnis(x); return; }
            if (pfad.equals("/api/admin/erstellen") && methode.equals("POST")) { erstellen(x); return; }
            if (pfad.equals("/api/admin/schliessen") && methode.equals("POST")) { schliessen(x); return; }
            if (pfad.equals("/api/admin/veroeffentlichen") && methode.equals("POST")) { veroeffentlichen(x);return;}
            if (pfad.equals("/api/bekanntmachungen") && methode.equals("GET")) { bekanntmachungen(x);return; }
            antwort(x, 404, "{\"fehler\":\"Endpunkt nicht gefunden\"}");
        } catch (DomaenenAusnahme | IllegalArgumentException e) {
            antwort(x, 400, jsonFehler(e.getMessage()));
        } catch (SecurityException e) {
            antwort(x, 403, jsonFehler(e.getMessage()));
        } catch (Exception e) {
            // Deliberately do not leak stack traces or private internal details to the browser.
            System.err.println("eVote-Webfehler: " + e.getClass().getSimpleName());
            antwort(x, 500, "{\"fehler\":\"Interner Fehler\"}");
        } finally {
            x.close();
        }
    }

    private void startseite(HttpExchange x) throws IOException {
        try (InputStream in = EVoteWebServer.class.getResourceAsStream("/ui/index.html")) {
            if (in == null) { antwort(x, 500, jsonFehler("UI-Ressource fehlt")); return; }
            byte[] daten = in.readAllBytes();
            header(x);
            x.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
            x.sendResponseHeaders(200, daten.length);
            x.getResponseBody().write(daten);
        }
    }

    private void login(HttpExchange x) throws IOException {
        Map<String, String> daten = formular(x);
        String id = anmeldung.authentifiziere(pflicht(daten, "email"), pflicht(daten, "passwort"));
        Nutzer konto = nutzer.findeNachId(id).orElseThrow(() -> new SecurityException("Konto fehlt"));
        byte[] tokenBytes = new byte[32];
        zufall.nextBytes(tokenBytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
        sitzungen.put(token, new Sitzung(id, clock.instant().plus(Duration.ofMinutes(30))));
        String rolle = konto instanceof Administrator ? "ADMIN" : "BUERGER";
        antwort(x, 200, "{\"token\":" + q(token) + ",\"rolle\":" + q(rolle) + "}");
    }

    private Nutzer angemeldet(HttpExchange x) {
        String kopf = x.getRequestHeaders().getFirst("Authorization");
        if (kopf == null || !kopf.startsWith("Bearer ")) {
            throw new SecurityException("Anmeldung erforderlich");
        }
        String token = kopf.substring("Bearer ".length());
        Sitzung session = sitzungen.get(token);
        if (session == null || !clock.instant().isBefore(session.gueltigBis())) {
            sitzungen.remove(token);
            throw new SecurityException("Sitzung abgelaufen oder ungültig");
        }
        return nutzer.findeNachId(session.nutzerId())
            .orElseThrow(() -> new SecurityException("Konto nicht verfügbar"));
    }

    private String admin(HttpExchange x) {
        Nutzer n = angemeldet(x);
        if (!(n instanceof Administrator)) { throw new SecurityException("Nur Administration erlaubt"); }
        return n.id();
    }

    private void uebersicht(HttpExchange x) throws IOException {
        StringJoiner eintraege = new StringJoiner(",", "[", "]");
        for (var a : adapter.uebersicht().alle()) {
            StringJoiner optionen = new StringJoiner(",", "[", "]");
            for (var o : a.optionen()) {
                optionen.add("{\"id\":" + q(o.id()) + ",\"text\":" + q(o.text()) + "}");
            }
            eintraege.add("{\"id\":" + q(a.id()) + ",\"titel\":" + q(a.titel())
                + ",\"beschreibung\":" + q(a.beschreibung()) + ",\"status\":" + q(a.status())
                + ",\"abstimmbar\":" + a.abstimmbar() + ",\"optionen\":" + optionen + "}");
        }
        antwort(x, 200, eintraege.toString());
    }

    private void abstimmen(HttpExchange x) throws IOException {
        Nutzer n = angemeldet(x);
        if (!(n instanceof Buerger)) { throw new SecurityException("Nur Bürger dürfen abstimmen"); }
        Map<String, String> daten = formular(x);
        adapter.stimmen().stimmeAbgeben(n.id(), pflicht(daten, "abstimmungId"), pflicht(daten, "optionId"));
        antwort(x, 200, "{\"meldung\":\"Stimme erfolgreich abgegeben\"}");
    }

    private void ergebnis(HttpExchange x) throws IOException {
        Map<String, String> query = parse(x.getRequestURI().getRawQuery());
        Abstimmungsergebnis r = adapter.ergebnisse().ladeErgebnis(pflicht(query, "abstimmungId"));
        StringJoiner werte = new StringJoiner(",", "{", "}");
        r.stimmenJeOption().forEach((k,v) -> werte.add(q(k) + ":" + v));
        antwort(x, 200, "{\"abstimmungId\":" + q(r.abstimmungId()) + ",\"gesamtstimmen\":"
            + r.gesamtstimmen() + ",\"stimmenJeOption\":" + werte + "}");
    }

    private void erstellen(HttpExchange x) throws IOException {
        String adminId = admin(x);
        Map<String, String> f = formular(x);
        String titel = pflicht(f, "titel"), beschreibung = pflicht(f, "beschreibung");
        String eins = pflicht(f, "option1"), zwei = pflicht(f, "option2");
        int minuten = Integer.parseInt(pflicht(f, "dauerMinuten"));
        if (minuten < 1 || minuten > 10080 || eins.equalsIgnoreCase(zwei)) {
            throw new IllegalArgumentException("Ungültige Laufzeit oder gleiche Antwortmöglichkeiten");
        }
        String id = "ab-" + UUID.randomUUID();
        Instant jetzt = clock.instant();
        adapter.verwaltung().erstelleAbstimmung(adminId, id, titel, beschreibung);
        adapter.verwaltung().zeitraumFestlegen(adminId, id,
            new Abstimmungszeitraum(jetzt.minusSeconds(1), jetzt.plus(Duration.ofMinutes(minuten))));
        adapter.verwaltung().optionHinzufuegen(adminId, id, new Abstimmungsoption("option-1", eins));
        adapter.verwaltung().optionHinzufuegen(adminId, id, new Abstimmungsoption("option-2", zwei));
        adapter.verwaltung().starteAbstimmung(adminId, id);
        antwort(x, 201, "{\"id\":" + q(id) + "}");
    }

    private void schliessen(HttpExchange x)
            throws IOException {

        String adminId = admin(x);

        String id = pflicht(
                formular(x), "abstimmungId"
        );

        adapter.verwaltung().schliesseAbstimmung(
                adminId, id
        );

        antwort(x, 200,
                "{\"meldung\":\"Abstimmung geschlossen "
                + "und Ergebnis berechnet\"}");
    }
    
    /*
     * Der Administrator muss dafür authentifiziert sein. 
     * Die fachliche Prüfung der Eigentümerschaft und des Ergebnisstatus erfolgt weiterhin im ErgebnisService.
     */
	private void veroeffentlichen(HttpExchange x)
	        throws IOException {
	
	    String adminId = admin(x);
	
	    String id = pflicht(
	            formular(x), "abstimmungId"
	    );
	
	    adapter.ergebnisse().veroeffentlicheErgebnis(
	            adminId, id
	    );
	
	    antwort(x, 200,
	            "{\"meldung\":\"Ergebnis veröffentlicht "
	            + "und Bekanntmachung erstellt\"}");
	}


	private void bekanntmachungen(HttpExchange x)
	        throws IOException {
	
	    StringJoiner eintraege =
	            new StringJoiner(",", "[", "]");
	
	    for (var b : adapter.bekanntmachungen()
	            .ladeBekanntmachungen()) {
	
	        eintraege.add(
	                "{\"abstimmungId\":"
	                + q(b.abstimmungId())
	                + ",\"veroeffentlichtAm\":"
	                + q(b.veroeffentlichtAm().toString())
	                + "}"
	        );
	    }
	
	    antwort(x, 200, eintraege.toString());
	}


    private static String pflicht(Map<String, String> f, String k) {
        String v = f.get(k);
        if (v == null || v.isBlank()) { throw new IllegalArgumentException(k + " fehlt"); }
        return v;
    }

    private static Map<String,String> formular(HttpExchange x) throws IOException {
        String typ = x.getRequestHeaders().getFirst("Content-Type");
        if (typ == null || !typ.startsWith("application/x-www-form-urlencoded")) {
            throw new IllegalArgumentException("Formulardaten erforderlich");
        }
        byte[] bytes = x.getRequestBody().readNBytes(8193);
        if (bytes.length > 8192) { throw new IllegalArgumentException("Anfrage zu groß"); }
        return parse(new String(bytes, StandardCharsets.UTF_8));
    }

    private static Map<String, String> parse(String roh) {
        Map<String, String> wert = new HashMap<>();
        if (roh == null || roh.isBlank()) return wert;
        for (String paar : roh.split("&")) {
            String[] kv = paar.split("=", 2);
            String k = URLDecoder.decode(kv[0], StandardCharsets.UTF_8);
            String v = URLDecoder.decode(kv.length == 2 ? kv[1] : "", StandardCharsets.UTF_8);
            wert.put(k, v);
        }
        return wert;
    }

    private static String jsonFehler(String m) { return "{\"fehler\":" + q(m) + "}"; }
    private static String q(String wert) {
        StringBuilder b = new StringBuilder("\"");
        for (char c : wert.toCharArray()) {
            if (c == '"' || c == '\\') b.append('\\').append(c);
            else if (c == '\n') b.append("\\n");
            else if (c == '\r') b.append("\\r");
            else if (c == '\t') b.append("\\t");
            else if (c < 32) b.append(String.format("\\u%04x", (int) c));
            else b.append(c);
        }
        return b.append('"').toString();
    }
    private static void header(HttpExchange x) {
        x.getResponseHeaders().set("Cache-Control", "no-store");
        x.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
        x.getResponseHeaders().set("Referrer-Policy", "no-referrer");
    }
    private static void antwort(HttpExchange x, int status, String json) throws IOException {
        header(x);
        x.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        byte[] data = json.getBytes(StandardCharsets.UTF_8);
        x.sendResponseHeaders(status, data.length);
        x.getResponseBody().write(data);
    }
}
