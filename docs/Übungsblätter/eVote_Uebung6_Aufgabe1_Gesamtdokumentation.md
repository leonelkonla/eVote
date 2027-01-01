# eVote – Übung 6, Aufgabe 1: Backend-Weiterentwicklung

**Modul:** Moderne Softwareentwicklung · Master Medieninformatik (online)  
**Projekt:** eVote – Bürgerbefragungen und Abstimmungen  
**Stand:** 01.01.2027, nach lokaler Qualitätssicherung  
**Entwicklungszweig:** `leonel` (Stand des Ausgangsarchivs; vor Commit lokal prüfen)  
**Status:** Implementierung und automatisierte Tests abgeschlossen; Git-Commit und Push lokal auszuführen.

## 1. Zusammenfassung

Aufbauend auf Übung 5 wurden zwei bestehende Domain-Events zu vollständigen ereignisgesteuerten Geschäftsprozessen weiterentwickelt. `AbstimmungGeschlossen` löst die automatische Berechnung und interne Speicherung des Abstimmungsergebnisses aus. `ErgebnisVeroeffentlicht` löst nach expliziter administrativer Freigabe die Erstellung einer öffentlichen Bekanntmachung aus. Ein erweiterter synchroner In-Memory-Event-Publisher verbindet die fachlichen Services mit typisierten Event-Handlern. Die bestehenden Bounded Contexts und die Plain-Java-/Maven-Architektur bleiben erhalten.

Der lokale Maven-Build vom 01.01.2027 bestätigt **100 ausgeführte Tests ohne Fehler, Fehlschläge oder übersprungene Tests**. PMD und CPD wurden erfolgreich ausgeführt. Die Test-Suite wuchs gegenüber dem dokumentierten Ausgangsstand von 63 auf 100 Tests (+58,7 %).

### Evidenz und Geltungsbereich

- Aufgabenstellung: `6.Übung.pdf`, Aufgabe 1.
- Ausgangsstand: hochgeladenes `eVote.zip` nach Übung 5, ergänzend Gesamtbericht und Übergabe zu Übung 6.
- Änderungsstand: gemeinsam erarbeitete Implementierungsschritte 1–4 und Rückmeldungen zur lokalen Umsetzung.
- Verifizierter Endstand: vom Entwickler übermitteltes Maven-, PMD- und CPD-Konsolenprotokoll vom 01.01.2027.
- Das aktualisierte Repository nach Übung 6 lag bei Erstellung dieses Berichts nicht erneut als ZIP vor. Die folgenden Klassenbeschreibungen und Codeausschnitte dokumentieren daher die gemeinsam erarbeitete Lösung, nicht einen unabhängig geprüften aktuellen Git-Diff. Der lokale Build ist durch das übermittelte Protokoll belegt; Commit, Push, CI-Lauf und neue Coverage-Prozentwerte sind nicht belegt.

## 2. Aufgabenstellung und Abgrenzung

Aufgabe 1 verlangt die Weiterentwicklung von mindestens zwei bereits begonnenen Domain-Events als Geschäftsprozesse. Bis zur finalen Abgabe sollen Domain-Logik, Repository-Anbindung, Event-Handling, Service-Layer und entsprechende Unit-Tests vollständig umgesetzt sein. Erwarteter Output ist implementierte Backend-Funktionalität mit Tests. Die DDD-konforme Struktur soll erhalten bleiben.

Nicht Teil dieses Abschlusses sind die vollständige GUI-Weiterentwicklung (Aufgabe 2), AOP-Analyse und AOP-Integration (Aufgabe 3) sowie die gesonderte LLM-Reflexion (Aufgabe 5). Eine minimale UI-Anpassung war bereits notwendig, um die geänderte Backend-Prozesssteuerung korrekt bedienen zu können.

## 3. Ausgangsarchitektur und fachlicher Kontext

| Bounded Context | Verantwortung | Relevante Komponenten |
|---|---|---|
| Nutzerverwaltung | Nutzer, Rollen, Verifikation | `NutzerService`, `Nutzer`, `Administrator`, `Buerger` |
| Abstimmungsverwaltung | Lebenszyklus, Eigentümer, Optionen, Zeitraum | `Abstimmung`, `AbstimmungService`, `AbstimmungRepository` |
| Stimmabgabe | Berechtigung, einmalige Teilnahme, Stimmzettel | `StimmabgabeApplicationService`, `Teilnahme`, `Stimmzettel` |
| Ergebnisauswertung | Berechnung, Freigabe, öffentliche Bekanntmachung | `ErgebnisService`, `Abstimmungsergebnis`, `ErgebnisBerechnungsService`, neu `Bekanntmachung` |

Die Abstimmung durchläuft `ENTWURF → AKTIV → GESCHLOSSEN`. Die bestehenden Regeln zu gültigen Optionen, Abstimmungszeitraum, Berechtigung und Doppelstimmen bleiben erhalten. Teilnahme und Stimmzettel werden getrennt modelliert; dies ist keine Garantie vollständiger Anonymität. Der Stimmzettel enthält keine Bürger-ID.

### Bereits vorhandene Events

| Event | Auswahl | Bedeutung |
|---|---|---|
| `AbstimmungGestartet` | Beibehalten | Abstimmung aktiviert |
| `StimmeAbgegeben` | Beibehalten | Gültige Stimme gespeichert |
| `AbstimmungGeschlossen` | Weiterentwickelt | Abstimmung beendet |
| `ErgebnisVeroeffentlicht` | Weiterentwickelt | Ergebnis öffentlich freigegeben |

Die Auswahl der letzten beiden Events ergibt einen zusammenhängenden Lebenszyklus und zeigt die fachliche Kommunikation zwischen Abstimmungsverwaltung und Ergebnisauswertung. Neue Event-Typen waren nicht erforderlich. Beide ausgewählten Events sind Records mit `String abstimmungId` und `Instant eingetretenAm`.

Vorher speicherte der Event-Publisher Ereignisse lediglich in einer Liste. Der HTTP-Adapter schloss die Abstimmung, berechnete das Ergebnis explizit und veröffentlichte es sofort. Nachher übernehmen Handler die automatischen Folgeaktionen, während die Freigabe eine getrennte administrative Aktion ist.

## 4. Architekturentscheidungen (ADR-Kurzfassung)

| ID | Entscheidung | Begründung / Konsequenz |
|---|---|---|
| ADR-01 | Zwei bestehende Events verwenden | Fachlich zusammenhängender Prozess; vorhandene Modellierung wiederverwenden |
| ADR-02 | Synchroner lokaler Dispatcher | Einfach, deterministisch testbar, kein Broker; Aufrufer wartet auf Handler |
| ADR-03 | Typisierte Handler mit Generics | Compilerunterstützung, keine fachlichen Fallunterscheidungen im Publisher |
| ADR-04 | Event-Liste erhalten | Bestehende Tests und Nachvollziehbarkeit; kein persistenter Event Store |
| ADR-05 | Bestehende Berechnungslogik wiederverwenden | DRY; gemeinsamer interner Berechnungspfad |
| ADR-06 | Automatische Berechnung, manuelle Freigabe | Keine vorzeitige Veröffentlichung; getrennte Verantwortlichkeiten |
| ADR-07 | Interner Event-Use-Case ohne Admin-ID | Keine erfundene Identität; Autorisierung erfolgt beim ursprünglichen administrativen Befehl |
| ADR-08 | Bekanntmachung im Kontext Ergebnisauswertung | Enger fachlicher Zusammenhang, kein zusätzlicher Bounded Context |
| ADR-09 | Bekanntmachung je Abstimmungs-ID eindeutig | Idempotenz mit natürlichem Schlüssel; Zeitstempel der ersten erfolgreichen Speicherung bleibt erhalten |
| ADR-10 | In-Memory und gemeinsamer Transaktionsmonitor | Bestehende Infrastruktur nutzen; keine ACID-Rollback-Garantie |
| ADR-11 | Keine neuen Maven-Abhängigkeiten | Plain Java, bestehende JUnit-/JaCoCo-/PMD-Werkzeuge ausreichend |
| ADR-12 | Handler im Composition Root registrieren | Explizite Verdrahtung in `Main`, `WebMain` und Webtests |
| ADR-13 | Minimale GUI-Anpassung jetzt | Vermeidung falscher Erfolgsmeldungen; vollständige GUI in Aufgabe 2 |

## 5. Schritt 1 – Event-Infrastruktur

Neue Schnittstelle `de.evote.application.eventhandler.DomainEventHandler<T extends DomainEvent>`:

```java
@FunctionalInterface
public interface DomainEventHandler<T extends DomainEvent> {
    void verarbeite(T ereignis);
}
```

`InMemoryEventPublisher` implementiert weiterhin `EventPublisher`. Die bisherige Methode `publiziere(DomainEvent)` und die unveränderliche Momentaufnahme `ereignisse()` bleiben bestehen. Neu ist `registriere(Class<T>, DomainEventHandler<T>)`.

Intern wird eine `ConcurrentHashMap<Class<? extends DomainEvent>, List<DomainEventHandler<DomainEvent>>>` verwendet. Die Handler-Listen und die Event-Liste verwenden `CopyOnWriteArrayList`. `computeIfAbsent` legt die Liste eines Event-Typs bei Bedarf an. Ein Adapter-Lambda verwendet `ereignistyp.cast(event)` für typgeprüfte Übergabe.

```java
// Kern der Registrierung
handler.computeIfAbsent(ereignistyp, typ -> new CopyOnWriteArrayList<>())
       .add(event -> eventHandler.verarbeite(ereignistyp.cast(event)));
// Kern der Publikation
Objects.requireNonNull(ereignis);
ereignisse.add(ereignis);
for (var eventHandler : handler.getOrDefault(ereignis.getClass(), List.of())) {
    eventHandler.verarbeite(ereignis);
}
```

Verarbeitung erfolgt synchron für den exakten konkreten Event-Typ. Mehrere registrierte Handler sind möglich. Ohne Handler bleibt die bisherige Protokollfunktion erhalten. Null-Ereignisse und Null-Registrierungsparameter werden abgelehnt. Exceptions werden weitergegeben; nachfolgende Handler werden bei einer Exception nicht mehr ausgeführt. Das Event bleibt im Speicher. Es gibt keine automatische Wiederholung und keine garantierte Zustellung.

Designbezug: Observer Pattern, Event Dispatcher, Open-Closed Principle, Separation of Concerns. Die Infrastruktur hängt nur vom Handler-Vertrag ab, nicht von den konkreten fachlichen Handlern.

## 6. Schritt 2 – Geschäftsprozess `AbstimmungGeschlossen`

### User Story und Regeln

Als Administrator möchte ich nach Schließung einer Abstimmung automatisch ein berechnetes Ergebnis erhalten, das erst nach meiner expliziten Freigabe öffentlich sichtbar wird.

- Nur der berechtigte Administrator/Eigentümer darf schließen.
- Der Status muss den Schließungsvorgang erlauben; nach Schließung ist keine Stimmabgabe mehr zulässig.
- Die Berechnung verwendet die gespeicherten Stimmzettel und vorhandenen Optionen; null Stimmen ergeben ein gültiges Ergebnis.
- Unbekannte oder nicht geschlossene Abstimmungen werden bei der Event-Verarbeitung abgelehnt.
- Das Ergebnis ist initial unveröffentlicht. Wiederholte Events dürfen es weder neu anlegen noch eine Freigabe zurücksetzen.

### Umsetzung

`AbstimmungService.schliesseAbstimmung(adminId, abstimmungId)` prüft den Eigentümer, schließt und speichert das Aggregat innerhalb der Transaktionsgrenze. Anschließend publiziert der Service `AbstimmungGeschlossen` außerhalb dieses Blocks. Der neue `AbstimmungGeschlossenHandler` delegiert an `ErgebnisService.verarbeiteAbstimmungGeschlossen(ereignis)`.

Der Service prüft die Existenz und den geschlossenen Status. Innerhalb des gemeinsamen Transaktionsmonitors wird das bestehende Ergebnis zurückgegeben oder erstmalig berechnet und gespeichert:

```java
return transaktion.ausfuehren(() -> {
    Abstimmung abstimmung = ladeGeschlosseneAbstimmung(ereignis.abstimmungId());
    return ergebnisse.findeNachAbstimmungId(abstimmung.id())
        .orElseGet(() -> berechneUndSpeichere(abstimmung));
});
```

`berechneUndSpeichere(Abstimmung)` verwendet den vorhandenen `ErgebnisBerechnungsService.berechne(abstimmung, stimmen.ladeStimmzettel(abstimmung.id()))` und speichert über `ErgebnisRepository.speichere`. Die bisherige explizite Methode `berechneErgebnis(adminId, abstimmungId)` bleibt verfügbar, verlangt weiterhin Berechtigung und lehnt eine erneute Berechnung ab. Damit bleiben bisherige Use-Cases und Tests kompatibel, solange sie ohne den automatisch registrierten Handler arbeiten. Im neuen normalen Programmablauf entfällt der explizite Berechnungsaufruf.

`ladeGeschlosseneAbstimmung` zentralisiert die Statusprüfung. `pruefeEigentuemerUndAbschluss` prüft Administratorrolle, E-Mail-Verifikation, Eigentümer und Abschluss. `ladeErgebnis` bleibt eine öffentliche Leseoperation ausschließlich für freigegebene Ergebnisse. Die interne Event-Verarbeitung ist kein ungeschützter HTTP-Use-Case.

```mermaid
sequenceDiagram
    actor A as Administrator
    participant S as AbstimmungService
    participant R as AbstimmungRepository
    participant P as InMemoryEventPublisher
    participant H as AbstimmungGeschlossenHandler
    participant E as ErgebnisService
    participant V as StimmabgabeRepository
    participant B as ErgebnisBerechnungsService
    participant ER as ErgebnisRepository
    A->>S: schliesseAbstimmung(adminId, id)
    S->>S: Berechtigung und Status prüfen
    S->>R: Geschlossene Abstimmung speichern
    S->>P: AbstimmungGeschlossen
    P->>H: verarbeite(event)
    H->>E: verarbeiteAbstimmungGeschlossen(event)
    E->>R: Geschlossene Abstimmung laden
    E->>ER: findeNachAbstimmungId(id)
    alt Noch kein Ergebnis
        E->>V: ladeStimmzettel(id)
        E->>B: berechne(abstimmung, stimmzettel)
        B-->>E: Unveröffentlichtes Ergebnis
        E->>ER: speichere(ergebnis)
    else Ergebnis vorhanden
        ER-->>E: Bestehendes Ergebnis
    end
    E-->>H: Ergebnis
    H-->>P: Verarbeitung abgeschlossen
    P-->>S: Rückkehr
    S-->>A: Erfolg
```

### Fehlersemantik

Schlägt die Berechnung nach der Schließung fehl, bleibt die Abstimmung geschlossen. Das Ergebnis kann fehlen. Die Exception wird weitergegeben. Der Test mit simulierter Speicherstörung zeigt, dass eine erneute Publikation des ursprünglichen Events nach Behebung des Fehlers erfolgreich sein kann. Eine automatische Retry-Queue oder ein Wiederherstellungsendpunkt ist nicht implementiert.

## 7. Schritt 3 – Geschäftsprozess `ErgebnisVeroeffentlicht`

### User Story und Regeln

Als Bürger möchte ich erkennen können, welche Abstimmungsergebnisse neu veröffentlicht wurden. Eine Bekanntmachung setzt ein tatsächlich freigegebenes Ergebnis voraus; pro Abstimmung ist höchstens eine Bekanntmachung zulässig. Keine personenbezogenen Abstimmungsdaten werden hinzugefügt. Bekanntmachungen werden öffentlich und absteigend nach Veröffentlichungszeitpunkt abgerufen; bei gleichem Zeitpunkt wird nach Abstimmungs-ID sortiert.

### Domänenmodell und Repository

`Bekanntmachung` ist ein unveränderlicher Java-Record:

```java
public record Bekanntmachung(String abstimmungId, Instant veroeffentlichtAm) {
    public Bekanntmachung {
        Objects.requireNonNull(abstimmungId);
        Objects.requireNonNull(veroeffentlichtAm);
        if (abstimmungId.isBlank()) {
            throw new IllegalArgumentException("Abstimmungs-ID darf nicht leer sein");
        }
    }
}
```

Der Record speichert keine Bürger-ID, Stimmzettel, Stimmenzahlen oder redundanten Titel. Der Schlüssel ist die Abstimmungs-ID. `BekanntmachungRepository` stellt drei Operationen bereit:

```java
Optional<Bekanntmachung> findeNachAbstimmungId(String abstimmungId);
Bekanntmachung speichereFallsNichtVorhanden(Bekanntmachung bekanntmachung);
List<Bekanntmachung> findeAlle();
```

`InMemoryBekanntmachungRepository` realisiert die Schnittstelle mit einer `HashMap<String, Bekanntmachung>`, synchronisierten Methoden, `computeIfAbsent` und `List.copyOf`. Der erste gespeicherte Hinweis bleibt erhalten. Die Eindeutigkeit gilt innerhalb der Repository-Instanz, nicht über verteilte Prozesse hinweg.

### Application Service und Handler

`ErgebnisService.veroeffentlicheErgebnis(adminId, abstimmungId)` prüft Berechtigung, Abschluss und vorhandenes Ergebnis. `Abstimmungsergebnis.freigeben()` erzeugt ein neues freigegebenes Ergebnis; eine zweite Freigabe wird abgelehnt. Nach Speicherung publiziert der Service `ErgebnisVeroeffentlicht`.

`ErgebnisVeroeffentlichtHandler` delegiert an `BekanntmachungService.verarbeiteErgebnisVeroeffentlicht(event)`. Der Service prüft über `ErgebnisService.ladeErgebnis(event.abstimmungId())`, dass das Ergebnis tatsächlich öffentlich ist. Danach erstellt er die Bekanntmachung mit dem Event-Zeitpunkt und speichert sie idempotent über `speichereFallsNichtVorhanden`.

Die öffentliche Lesemethode nutzt funktionale Java-Konzepte:

```java
return repository.findeAlle().stream()
    .sorted(Comparator.comparing(Bekanntmachung::veroeffentlichtAm)
        .reversed().thenComparing(Bekanntmachung::abstimmungId))
    .toList();
```

Damit entsteht eine unveränderliche, deterministisch sortierte Ergebnisliste. Das ist zugleich eine Grundlage für Übung 7 (funktionale Programmierung).

```mermaid
sequenceDiagram
    actor A as Administrator
    participant E as ErgebnisService
    participant ER as ErgebnisRepository
    participant P as EventPublisher
    participant H as ErgebnisVeroeffentlichtHandler
    participant S as BekanntmachungService
    participant R as BekanntmachungRepository
    A->>E: veroeffentlicheErgebnis(adminId, id)
    E->>E: Berechtigung und Abschluss prüfen
    E->>ER: Freigegebenes Ergebnis speichern
    E->>P: ErgebnisVeroeffentlicht
    P->>H: verarbeite(event)
    H->>S: verarbeiteErgebnisVeroeffentlicht(event)
    S->>E: ladeErgebnis(id)
    E-->>S: Öffentliches Ergebnis
    S->>R: speichereFallsNichtVorhanden(Bekanntmachung)
    R-->>S: Neue oder vorhandene Bekanntmachung
    S-->>H: Erfolg
    H-->>P: Rückkehr
    P-->>E: Rückkehr
    E-->>A: Erfolg
```

Eine fehlgeschlagene Bekanntmachungserstellung nimmt die Freigabe nicht zurück. Eine Wiederverarbeitung des ursprünglichen Events ist konzeptionell möglich; der Fehlerfall wurde für diesen zweiten Handler nicht gesondert durch einen Speicherstörungstest nachgewiesen. Es wurde kein E-Mail- oder Push-Dienst implementiert.

## 8. Schritt 4 – Integration

`Main` und `WebMain` dienen als Composition Roots. Beide erzeugen eine gemeinsame Transaktionsgrenze und einen gemeinsamen Event-Publisher für die beteiligten Services, ein Bekanntmachungsrepository und einen Bekanntmachungsservice. Die Handler werden vor der Ausführung der Geschäftsprozesse registriert:

```java
events.registriere(AbstimmungGeschlossen.class,
    new AbstimmungGeschlossenHandler(ergebnisse));
events.registriere(ErgebnisVeroeffentlicht.class,
    new ErgebnisVeroeffentlichtHandler(bekanntmachungService));
```

In `Main` wird die explizite Berechnung entfernt. Der Demonstrationsablauf zeigt Schließung, automatisch intern berechnetes Ergebnis, separate Freigabe und Bekanntmachung. `WebMain` übergibt den Bekanntmachungsservice zusätzlich an den Webserver. `TestSzenario` bleibt unverändert; die Webtests registrieren die Handler in ihrer Server-Hilfsmethode, damit alte Tests zur manuellen Berechnung unabhängig bleiben.

### Systemarchitektur

```mermaid
flowchart TD
    UI[HTML CSS JavaScript] --> HTTP[EVoteWebServer]
    HTTP --> AS[AbstimmungService]
    HTTP --> ES[ErgebnisService]
    HTTP --> BS[BekanntmachungService]
    AS -->|publiziert AbstimmungGeschlossen| EP[InMemoryEventPublisher]
    ES -->|publiziert ErgebnisVeroeffentlicht| EP
    EP --> H1[AbstimmungGeschlossenHandler]
    EP --> H2[ErgebnisVeroeffentlichtHandler]
    H1 --> ES
    H2 --> BS
    ES --> D[ErgebnisBerechnungsService]
    ES --> ER[ErgebnisRepository]
    ES --> SR[StimmabgabeRepository]
    AS --> AR[AbstimmungRepository]
    BS -->|Freigabestatus prüfen| ES
    BS --> BR[BekanntmachungRepository]
    ER -. implementiert durch .- IER[InMemoryErgebnisRepository]
    BR -. implementiert durch .- IBR[InMemoryBekanntmachungRepository]
```

Die Pfeile zeigen vereinfachte Laufzeitaufrufe bzw. Repository-Realisierungen, keine vollständige UML-Abhängigkeitsanalyse. Die Domäne bleibt unabhängig von konkreten HTTP- und Speicheradaptern.

### HTTP-Vertrag

| Methode | Pfad | Zugriff | Verhalten |
|---|---|---|---|
| GET | `/` | Öffentlich | Weboberfläche |
| GET | `/api/abstimmungen` | Öffentlich | Übersicht der Abstimmungen |
| POST | `/api/login` | Öffentlich | Authentifizierung, Sitzungstoken |
| POST | `/api/stimmen` | Bürger | Stimmabgabe (`abstimmungId`, `optionId`) |
| GET | `/api/ergebnisse?abstimmungId=…` | Öffentlich | Nur freigegebene Ergebnisse |
| POST | `/api/admin/erstellen` | Admin | Abstimmung erstellen und starten |
| POST | `/api/admin/schliessen` | Admin | **Geändert:** schließen und automatisch intern berechnen |
| POST | `/api/admin/veroeffentlichen` | Admin | **Neu:** explizit freigeben, Bekanntmachung erzeugen |
| GET | `/api/bekanntmachungen` | Öffentlich | **Neu:** sortierte Bekanntmachungen |

Die beiden Admin-POSTs benötigen `abstimmungId` als Formulardatum und den Bearer-Sitzungstoken. Die Benutzeridentität wird aus der serverseitigen Sitzung ermittelt, nicht aus einer frei übergebenen Benutzer-ID. Das Backend erzwingt Rolle und fachliche Berechtigungen. Der HTTP-Adapter behält die bestehenden Statuskonventionen bei: 200 bei Erfolg, 400 bei fachlich ungültigen Operationen/Eingaben, 403 bei fehlender Sitzung oder Rolle, 404 bei unbekannter Route und 500 bei unerwarteten technischen Fehlern. Interne Stacktraces werden nicht an den Browser ausgegeben.

Beispiel für `GET /api/bekanntmachungen` vor der Freigabe: `[]`. Danach (illustrativer Zeitstempel):

```json
[{"abstimmungId":"stadtpark","veroeffentlichtAm":"2027-01-01T18:43:00Z"}]
```

### Minimale GUI-Anpassung

In `src/main/resources/ui/index.html` wird der kombinierte Button „Schließen & Ergebnis freigeben“ durch getrennte Aktionen ersetzt. Bei `AKTIV` erscheint „Abstimmung schließen“, bei `GESCHLOSSEN` „Ergebnis veröffentlichen“. Beide verwenden die vorhandene `api()`-Hilfsfunktion, deaktivieren den Button während des Requests, behandeln Fehler mit `meldung()` und laden anschließend die Übersicht neu.

Der Freigabebutton kann nach der Freigabe noch sichtbar bleiben. Die zweite Freigabe wird im Backend abgelehnt. Ein eindeutiger Ergebnisstatus, eine berechtigte interne Admin-Vorschau und die GUI-Anzeige der Bekanntmachungen gehören zu Aufgabe 2.

## 9. Dateistruktur und Änderungsinventar

Die folgenden Pfade beziehen sich auf das gemeinsam erarbeitete Änderungsset. `+` = neu, `~` = angepasst, unmarkierte Dateien sind relevante bestehende Komponenten.

```text
eVote/
├── src/main/java/de/evote/
│   ├── Main.java                                      ~
│   ├── application/
│   │   ├── AbstimmungService.java
│   │   ├── AbstimmungsUebersichtService.java
│   │   ├── ErgebnisService.java                       ~
│   │   ├── BekanntmachungService.java                  +
│   │   └── eventhandler/
│   │       ├── DomainEventHandler.java                 +
│   │       ├── AbstimmungGeschlossenHandler.java        +
│   │       └── ErgebnisVeroeffentlichtHandler.java      +
│   ├── domain/
│   │   ├── abstimmungsverwaltung/ (unverändert)
│   │   ├── ereignisse/ (vier bestehende Events)
│   │   ├── ergebnisauswertung/
│   │   │   ├── Abstimmungsergebnis.java
│   │   │   ├── ErgebnisBerechnungsService.java
│   │   │   ├── ErgebnisRepository.java
│   │   │   ├── Bekanntmachung.java                     +
│   │   │   └── BekanntmachungRepository.java            +
│   │   ├── gemeinsam/ (DomainEvent, EventPublisher, TransaktionsGrenze)
│   │   ├── nutzerverwaltung/ (unverändert)
│   │   └── stimmabgabe/ (unverändert)
│   ├── infrastructure/
│   │   ├── InMemoryEventPublisher.java                 ~
│   │   ├── InMemoryBekanntmachungRepository.java        +
│   │   └── weitere bestehende Adapter
│   └── ui/
│       ├── WebMain.java                                ~
│       └── EVoteWebServer.java                         ~
├── src/main/resources/ui/
│   └── index.html                                     ~
├── src/test/java/de/evote/
│   ├── InMemoryEventPublisherTest.java                 +
│   ├── AbstimmungGeschlossenHandlerTest.java           +
│   ├── BekanntmachungTest.java                         +
│   ├── ErgebnisVeroeffentlichtHandlerTest.java         +
│   ├── WebFrontendIntegrationTest.java                 ~
│   └── weitere bestehende Tests und TestSzenario.java
├── pom.xml                                            (keine Änderung vorgesehen)
├── .github/workflows/maven-ci.yml                      (keine Änderung vorgesehen)
└── docs/Übungsblätter/
    └── eVote_Uebung6_Aufgabe1_Gesamtdokumentation.md     + (empfohlener Ablageort)
```

Summe des geplanten Änderungssatzes: 7 neue produktive Java-Dateien, 4 neue Testdateien, 5 angepasste produktive Java-Dateien, 1 angepasste Testdatei, 1 angepasste HTML-Datei sowie dieser Bericht. Das lokale Buildprotokoll bestätigt 48 produktive und 14 Test-Quelldateien. JaCoCo meldet 42 analysierte Klassen; die Klassenzahl ist nicht identisch mit der Zahl der Java-Quelldateien.

## 10. Teststrategie und Testinventar

Die Entwicklung orientierte sich am TDD-Zyklus Red–Green–Refactor: gewünschtes Verhalten in Tests formulieren, notwendige Implementierung ergänzen, gemeinsame Logik extrahieren und Regressionstests ausführen. Die anfänglichen Tests konnten teilweise erst nach Einführung neuer Schnittstellen kompiliert werden; ein separat protokollierter ausführbarer Red-Lauf liegt nicht vor. Die abschließende Green-Phase ist durch das lokale Buildprotokoll belegt.

| Neue bzw. erweiterte Suite | Anzahl | Abgedeckte Fälle |
|---|---:|---|
| `InMemoryEventPublisherTest` | 7 | Event-Liste, Empfang, Typfilter, mehrere Handler, ohne Handler, null, Exception |
| `AbstimmungGeschlossenHandlerTest` | 10 | automatische Berechnung, null Stimmen, private Ergebnisse, Idempotenz, aktive/unbekannte Abstimmung, unberechtigter Benutzer, ungültige Stimmzettel, Erhalt der Freigabe, Retry nach Speicherfehler |
| `BekanntmachungTest` | 5 | gültiges Objekt, leere/blanke/null ID, null Zeitpunkt |
| `ErgebnisVeroeffentlichtHandlerTest` | 10 | Bekanntmachung nach Freigabe, nicht nach Schließung, unveröffentlicht/unbekannt, Duplikate, unveränderter Zeitstempel, Berechtigung, Abruf, Sortierung, unveränderliche Liste |
| `WebFrontendIntegrationTest` | 8 (vorher 3) | Login und Doppelstimme, getrennte Freigabe, Bürgerrechte, Bekanntmachungs-API, unberechtigte Freigabe, doppelte Freigabe, aktive Abstimmung, fehlender Login |

32 neue Testmethoden in vier neuen Klassen plus 5 zusätzliche Webtests ergeben 37 zusätzliche Testmethoden. Die bestehenden Tests bleiben als Regressionsbasis erhalten.

### Entwicklung der Suite

| Stand | Testmethoden | Zuwachs |
|---|---:|---:|
| Übung 5 | 63 | – |
| Schritt 1 | 70 | +7 |
| Schritt 2 | 80 | +10 |
| Schritt 3 | 95 | +15 |
| Schritt 4/5 | 100 | +5 |

Die Zwischenwerte sind aus dem dokumentierten Änderungsumfang abgeleitet; der Endwert 100 ist tatsächlich durch die Maven-Ausgabe bestätigt.

## 11. Schritt 5 – Qualitätssicherung (tatsächliche Messung)

Die Qualitätssicherung wurde bewusst auf den vollständigen Maven-Build und die vorhandenen statischen Analysewerkzeuge begrenzt. Eine erneute umfassende Metrikanalyse wie in Übung 5 war für den aktuellen Entwicklungsstand nicht erforderlich.

### Umgebung

| Komponente | Version |
|---|---|
| Windows | Windows 11, amd64; Konsole 10.0.26300.10251 |
| Java im Terminal | Temurin 25.0.5.1 LTS |
| Java für Maven | Oracle JDK 25.0.4.1 |
| Apache Maven | 3.10.2 |
| Maven Compiler | 3.14.1, release 25 |
| Maven Surefire | 3.5.6 |
| JaCoCo | 0.8.16 |
| Maven PMD Plugin | 3.28.0 |
| PMD | 7.17.0 |

Terminal und Maven nutzen unterschiedliche JDK-Installationen derselben Hauptversion. Der Build ist erfolgreich; Vereinheitlichung bleibt ein optionaler Reproduzierbarkeitsschritt.

### Nachweise vom 01.01.2027 (MEZ)

| Befehl | Ergebnis | Dauer | Abschluss |
|---|---|---:|---|
| `mvn clean verify` | BUILD SUCCESS | 42,799 s | 20:34:27 |
| `mvn pmd:pmd` | BUILD SUCCESS | 40,427 s | 20:37:34 |
| `mvn pmd:cpd` | BUILD SUCCESS | 13,986 s | 20:46:41 |

Auszug aus dem übermittelten Buildprotokoll (relevante Zeilen):

```text
Compiling 48 source files with javac [debug release 25] to target\classes
Compiling 14 source files with javac [debug release 25] to target\test-classes
Tests run: 100, Failures: 0, Errors: 0, Skipped: 0
Building jar: ...\target\evote-1.0-SNAPSHOT.jar
Analyzed bundle 'evote' with 42 classes
BUILD SUCCESS
Total time: 42.799 s
Finished at: 2027-01-01T20:34:27+01:00
```

Die erfolgreiche Ausführung der PMD-/CPD-Berichtsziele beweist nicht automatisch null Regelverstöße oder null Duplikate. Die aktuellen Berichte wurden nicht übermittelt. Neue JaCoCo-Prozentwerte werden daher ebenfalls nicht angegeben. Als historische Vergleichswerte aus `target/site/jacoco/jacoco.xml` im Ausgangsarchiv stehen 2.423/3.288 Instructions (73,7 %), 147/234 Branches (62,8 %) und 452/582 Lines (77,7 %) zur Verfügung. Keine Aussage über die Veränderung der Coverage ohne neue Messwerte.

### Ergebnisbewertung

Alle 100 ausgeführten Tests waren erfolgreich. Der Build erzeugte das JAR und führte die JaCoCo-Analyse aus. Die statischen Analysen konnten erfolgreich gestartet und abgeschlossen werden. Das belegt die technische Funktionsfähigkeit im Umfang der automatisierten Test-Suite; eine vollständige Fehlerfreiheit oder Produktivreife folgt daraus nicht.

## 12. Anforderungserfüllung und Architekturreview

| Anforderung aus Aufgabe 1 | Umsetzung | Evidenz |
|---|---|---|
| Mindestens zwei Events | Schließung und Veröffentlichung | Zwei konkrete Handler, Event-Tests |
| Vollständige Domain-Logik der gewählten Prozesse | Berechnung, Freigabe, Bekanntmachungsinvarianten | Domain- und Service-Tests |
| Repository-Anbindung | Ergebnis- und Bekanntmachungsrepository | Handler- und Integrationstests |
| Event-Handling | Generischer Dispatcher und konkrete Handler | Publisher-Tests, Geschäftsprozesstests |
| Service-Layer | ErgebnisService und BekanntmachungService | Service-/Handler-Tests |
| Unit-Tests | Validierung, Berechnung, Idempotenz, Fehlerfälle | 100 erfolgreiche Tests insgesamt |
| Funktionale Backend-Integration | Main/WebMain, getrennte HTTP-Aktionen | Acht Web-Integrationstests |
| DDD-konforme Struktur | Vier Kontexte, fachliche Objekte, Repository-Ports | Dokumentierter Architekturentwurf |

SOLID: Handler delegieren statt Berechnungslogik zu duplizieren (SRP); neue Handler können ohne neue Publisher-Fallunterscheidungen registriert werden (OCP); kleine Schnittstellen unterstützen ISP; Repository-Abstraktionen und Constructor Injection unterstützen DIP. Die vollständige Einhaltung von LSP wurde nicht durch separate Vertragstests nachgewiesen. Konkrete Service-Abhängigkeiten und umfangreiche Composition Roots bleiben als mögliche Verbesserungen bestehen.

Weitere verwendete Patterns: Repository, Observer/Event Dispatcher, Adapter, Application Service, Dependency Injection und Composition Root. Die Anwendung bleibt ein modularer Monolith; keine Umstellung auf Microservices oder Spring Boot.

## 13. Grenzen und Technical Debt

| Thema | Konsequenz | Behandlung |
|---|---|---|
| In-Memory-Speicher | Daten, Events und Bekanntmachungen gehen beim Neustart verloren | Perspektivische Persistenz |
| Kein automatischer Retry / Outbox | Fehlgeschlagene Folgeaktionen können manuelle Wiederverarbeitung erfordern | Fehler- und Zustellkonzept bei Bedarf erweitern |
| Kein Rollback | Schließung/Freigabe kann trotz Folgefehler bereits gespeichert sein | Keine ACID-Garantie behaupten; später Transaktionskonzept |
| Event-Liste wächst | Unbegrenztes Wachstum bei langem Betrieb | Begrenzung oder persistente Speicherung später |
| Synchroner Dispatcher | Handler blockieren Aufrufer; Exception stoppt folgende Handler | Für Prototyp akzeptiert; bei Ausbau prüfen |
| Zeitstempel aus Event | Erste erfolgreiche Bekanntmachung behält den Event-Zeitpunkt | Interne vertrauenswürdige Event-Quelle; keine externe Event-API |
| Admin-Vorschau / Status | Freigabebutton ggf. nach Veröffentlichung sichtbar; keine interne Vorschau | Aufgabe 2 |
| Bekanntmachungen nur über API | Noch keine vollständige Anzeige in GUI | Aufgabe 2 |
| Webserver und Verdrahtung | Umfangreiche Adapterklasse, ähnliche Initialisierung in mehreren Einstiegspunkten | Gezieltes Refactoring prüfen |
| Logging / Performance | Keine zentrale aspektorientierte Instrumentierung | Aufgabe 3 |
| PMD-/CPD-Integration | Berichtserzeugung nicht automatisch gleichbedeutend mit Quality Gate | Bei Bedarf `pmd:check` / `pmd:cpd-check` in CI |
| Lokale Demo-Sicherheit | Kein produktiver Wahlbetrieb, kein TLS; Demo-Konten und RAM-Sitzungen | Nur Loopback, keine realen Abstimmungsdaten |

Sicherheitsrelevante Regeln bleiben im Backend. Der interne Event-Handler darf nicht als frei aufrufbarer HTTP-Endpunkt verfügbar werden. Bei späterem Logging keine Passwörter, Sitzungstokens, Stimmzettel oder Zuordnung von Bürgern zu Stimmen protokollieren.

## 14. Übergabe an Aufgabe 2 – Frontend-Weiterentwicklung

### Ausgangspunkt

`WebMain.java` startet die lokale Web-Demo. Die Oberfläche liegt in `src/main/resources/ui/index.html` (HTML, CSS, JavaScript ohne zusätzliches Frontend-Framework). Der HTTP-Adapter `EVoteWebServer.java` verwendet den JDK-HTTP-Server. Demo-Adresse: `http://127.0.0.1:8080`. Die vorhandenen Demo-Konten aus Übung 5 bleiben die Testgrundlage; keine realen Zugangsdaten verwenden.

### Empfohlener Arbeitsplan

1. Aktuellen `src`-Stand einschließlich der Änderungen aus Aufgabe 1 prüfen. Nicht erneut die alten Übung-5-Dateien über die neuen Implementierungen kopieren.
2. Ergebnisstatus eindeutig modellieren: aktiv, geschlossen/ausstehend, berechnet/intern, veröffentlicht. Die Möglichkeit einer fehlgeschlagenen Berechnung berücksichtigen.
3. Übersicht um einen geeigneten Freigabestatus ergänzen, ohne unveröffentlichte Stimmenzahlen öffentlich preiszugeben. Bei Bedarf berechtigten Admin-Lese-Use-Case für interne Vorschau entwickeln; Eigentümerprüfung und Rollenprüfung serverseitig erzwingen.
4. Admin-Aktionen abhängig vom tatsächlichen Status und Berechtigung anzeigen. Schließung und Freigabe getrennt halten; Bestätigungen, Ladezustände und aussagekräftige Fehler behandeln.
5. Bekanntmachungsbereich mit `GET /api/bekanntmachungen` integrieren. Titel über die Abstimmungsübersicht zuordnen und auf das freigegebene Ergebnis verweisen. Sichere Textdarstellung statt ungeprüfter HTML-Injektion.
6. Formulare, Pflichtfelder, Zeitraum und Antwortoptionen mit verständlichen Rückmeldungen validieren; verbindliche Validierung weiterhin im Backend.
7. Responsive Layout, Tastaturbedienung und konsistentes Fehlerhandling verbessern.
8. Tests für neue HTTP-Verträge, Berechtigungsgrenzen und Fehlerfälle ergänzen. Browserdurchlauf und `mvn clean verify` wiederholen.

### Abnahmeszenario für die GUI

Bürger meldet sich an und stimmt ab; zweite Stimme wird abgelehnt. Admin schließt die Abstimmung; Ergebnis wird intern berechnet und bleibt für öffentliche Abrufe unsichtbar. Admin prüft und veröffentlicht das Ergebnis. Bürger sieht das freigegebene Ergebnis und genau eine öffentliche Bekanntmachung. Zweite Freigabe bzw. wiederholtes Event erzeugt keine zusätzliche Bekanntmachung. Fehlerzustände werden verständlich angezeigt. Diese Checkliste ist eine Zielvorgabe für Aufgabe 2, kein separat belegter Browser-Testbericht.

### Vorbereitung auf Aufgabe 3

Potenzielle Querschnittsbelange: technische Aufrufprotokollierung, Laufzeitmessung, Fehlerlogging und Transaktionskoordination. AOP-Technologie passend zu Java 25, Maven, Eclipse und JaCoCo auswählen. Spring AOP benötigt geeignete Proxy-Integration; AspectJ benötigt kompatibles Weaving. Annotationen allein sind kein Nachweis eines laufenden Aspekts. Die fachliche Doppelstimmenregel und die Ergebnisfreigabe gehören weiterhin in die Domäne bzw. Application Services. Eine endgültige AOP-Technologieentscheidung wurde hier nicht getroffen.

## 15. Schritt 6 – Versionsverwaltung

Empfohlener Ablageort dieses Berichts: `docs/Übungsblätter/eVote_Uebung6_Aufgabe1_Gesamtdokumentation.md` (Ordnername im lokalen Eclipse-Projekt prüfen). Die vorhandene `.gitignore` im Ausgangsarchiv schließt u. a. `target/`, `bin/`, IDE-Einstellungen, `*.class` und `*.log` aus. Bereits getrackte Dateien werden durch `.gitignore` nicht automatisch entfernt.

Im Windows-Terminal aus dem Projektverzeichnis:

```bat
cd /d C:\Users\konla\git\eVote
git branch --show-current
git status --short
git diff --stat
```

Nur auf dem vorgesehenen Entwicklungszweig `leonel` fortfahren. Vor dem Staging prüfen, dass keine Zugangsdaten oder unbeabsichtigten Dateien enthalten sind. Danach alle gewünschten neuen und geänderten Dateien aufnehmen:

```bat
git add -A
git diff --cached --stat
git diff --cached --check
git status
git commit -m "feat: implement event-driven result workflows (exercise 6 task 1)"
git push -u origin leonel
git status
git log -1 --oneline
```

Falls der Push wegen neuer Remote-Commits abgelehnt wird, nicht mit `--force` überschreiben. Zuerst `git fetch origin` und die Abweichung prüfen. Nach erfolgreichem Push GitHub Actions → Maven CI → Branch `leonel` prüfen. Ein Commit-Hash oder CI-Ergebnis wird erst nach tatsächlicher Ausführung festgehalten. Kein Merge nach `main` ohne Abstimmung im Team.

## 16. Fazit

Die beiden bestehenden Domain-Events wurden zu fachlichen Folgeprozessen erweitert. Die automatische Ergebnisberechnung und die getrennte Veröffentlichung mit Bekanntmachung verdeutlichen den Nutzen der ereignisgesteuerten Architektur im modularen Java-Projekt. Die bestehende Geschäftslogik und Repository-Abstraktion konnten wiederverwendet werden. Die Test-Suite wurde um 37 Testmethoden erweitert und der vollständige lokale Maven-Build mit 100 erfolgreichen Tests abgeschlossen. Die PMD- und CPD-Berichte wurden erfolgreich erzeugt. Die verbleibenden Einschränkungen der In-Memory-Architektur und die noch ausstehende GUI-/AOP-Weiterentwicklung sind dokumentiert. Damit steht eine nachvollziehbare Grundlage für Aufgabe 2 und die spätere finale Projektdokumentation zur Verfügung.
