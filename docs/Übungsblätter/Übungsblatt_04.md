# eVote – Übung: 4 – Advanced Java, Test-Driven Design und LLM-gestützte Entwicklung


# Aufgabe 1 – Review der Implementierungsstrategie

## Ausgangslage aus Übung 3

In Übung 3 wurden die 04 Bounded Contexts, ein DDD-orientiertes Klassenmodell und ein modularer Monolith vereinbart. `Abstimmung` kontrolliert Status, Optionen und Zeitraum, während die Stimmabgabe `Teilnahme` und `Stimmzettel` trennt und eine einzelne Teilnahme pro `(buergerId, abstimmungId)` erzwingt. Die Persistenz soll über Repository-Ports ansprechbar sein; eine echte Datenbank war vorerst offen. Die ursprüngliche Reihenfolge begann mit Domänenobjekten, führte dann Nutzerkonten und Stimmabgabe ein und endete bei Ergebnissen, UI und CI.

## Konkretes LLM-Review mit kritischer Bewertung

**Prompt an das LLM:**

> Prüfe den eVote-Entwurf aus Übung 3 mit den vier Kontexten Nutzerverwaltung, Abstimmungsverwaltung, Stimmabgabe und Ergebnisauswertung. Wir verwenden einen modularen Monolithen mit Repository-Ports, deutscher Ubiquitous Language, getrennten Teilnahme-/Stimmzetteldaten und einer einmaligen Stimmabgabe. Nenne mindestens drei überprüfbare Verbesserungen an Domain Events, Reihenfolge und Konsistenz. Bewerte Risiken, Aufwand und Eignung für eine einwöchige Lehrübung. Erhalte bestehende DDD-Entscheidungen, soweit kein konkretes Gegenargument vorliegt.

| LLM-Vorschlag | Entscheidung | Fachliche Begründung |
|---|---|---|
| Domain-Events als eigene immutable `record`s mit Anlass und klaren Payloads definieren | **Übernehmen** | Die Ereignisse sind testbar und lassen sich einem konkreten Anwendungsfall zuordnen. |
| Entwicklung auf einen vollständigen Ablauf vom aktiven Voting bis zur Veröffentlichung ausrichten | **Übernehmen** | Bounded Contexts werden nicht nur isoliert, sondern über Schnittstellen zusammen getestet. |
| Doppelstimmenschutz nicht nur durch Vorprüfung, sondern durch atomare Repo-Operation absichern | **Übernehmen** | Eine reine `hatTeilgenommen`-Abfrage erzeugt Race Conditions. |
| Vier einzelne Microservices mit Kafka-/RabbitMQ-Eventbroker einführen | **Ablehnen** | Betrieb, Deployment und verteilte Transaktionen wären für Übung 4 unverhältnismäßig. |

## Priorisierte Events und ihre Verantwortlichkeiten

| Event | Entsteht, wenn … | Emittierender Kontext | Minimaler Payload |
|---|---|---|---|
| `AbstimmungGestartet` | gültiger Entwurf in Status `AKTIV` gewechselt ist | Abstimmungsverwaltung | `abstimmungId`, `eingetretenAm` |
| `StimmeAbgegeben` | Teilnahme **und** Stimmzettel gemeinsam gespeichert wurden | Stimmabgabe | `abstimmungId`, `eingetretenAm` |
| `AbstimmungGeschlossen` | aktive Abstimmung den Zustand `GESCHLOSSEN` erreicht | Abstimmungsverwaltung | `abstimmungId`, `eingetretenAm` |
| `ErgebnisVeroeffentlicht` | zuvor berechnetes Ergebnis nach Abschluss explizit freigegeben wurde | Ergebnisauswertung | `abstimmungId`, `eingetretenAm` |

**Datenminimierung:** Obwohl früher auch `optionId` im Event diskutiert wurde, enthält `StimmeAbgegeben` in dieser Musterimplementierung **keine Bürger- oder Options-ID**. Das Ergebnis wird aus den gespeicherten `Stimmzettel`-Objekten berechnet und nicht aus einem möglicherweise lückenhaften Event-Log. Der Event-Zeitpunkt kann nach wie vor korrelierbar sein; Events werden nicht extern übertragen. `AbstimmungGestartet` meldet den Statuswechsel; ob zum Abgabezeitpunkt wirklich gewählt werden darf, prüft zusätzlich der Zeitraum.

## Optimierte Entwicklungsreihenfolge

1. `Abstimmungszeitraum`, `Abstimmungsoption`, `Abstimmung` und ihre isolierten Tests.
2. `Nutzer`, `Buerger`, `Administrator`, einfache E-Mail- und Passwortvalidierung.
3. `Teilnahme`, `Stimmzettel`, `StimmabgabeApplicationService` und atomare In-Memory-Repositories.
4. Vier Domain Events; Ereignisse erst nach erfolgreicher Speicherung.
5. Abschluss, Ergebnisberechnung, Ergebnisfreigabe und durchgängiger Integrationstest.
6. Maven-/GitHub-Actions-Konfiguration, Testnachweise und technische Reflexion.

### Abgabefassung Aufgabe 1 (6 Sätze)

Unsere bisherige Implementierungsstrategie basiert auf einem modularen Monolithen mit den Bounded Contexts Nutzerverwaltung, Abstimmungsverwaltung, Stimmabgabe und Ergebnisauswertung. 
- Das LLM-Review schlug vor, die Domain Events genauer zu strukturieren, den vollständigen Abstimmungsprozess früher durchgängig zu prüfen und die atomare Speicherung von Teilnahme und Stimmzettel stärker abzusichern. 
- Diese drei Vorschläge wurden übernommen, während eigenständige Microservices und ein externer Message Broker wegen des unverhältnismäßigen Aufwands abgelehnt wurden. 
- Die wichtigsten Domain Events sind `AbstimmungGestartet`, `StimmeAbgegeben`, `AbstimmungGeschlossen` und `ErgebnisVeroeffentlicht`, wobei Ereignisse erst nach erfolgreichen Zustandsänderungen publiziert werden. 
- Die optimierte Entwicklung beginnt mit der getesteten Abstimmungsdomäne, führt anschließend Nutzerberechtigungen und Stimmabgabe ein und ergänzt danach Ereignisse, Auswertung und Integration. Die fachlichen Grenzen und Repository-Ports aus unser Übung 3 bleiben erhalten, sodass Änderungen testbar und eine spätere Datenbankanbindung möglich bleiben.

---

# Aufgabe 2 – Testfälle mit LLM generieren und validieren (TDD Schritt 1)

## Erster Baustein und Prompt

Der erste klar abgrenzbare Baustein ist `Abstimmungszeitraum`, weil seine Grenzbedingungen für jede spätere Stimmabgabe entscheidend sind. Zusätzlich wird `EmailAdresse` als gezieltes Regex-Validierungsbeispiel verwendet.

**Testgenerierungs-Prompt:**

> Entwirf für Java 21 und JUnit 5 Tests für einen unveränderlichen `Abstimmungszeitraum(Instant beginn, Instant ende)`. Regeln: Nullwerte werden abgelehnt; das Ende muss strikt nach dem Beginn liegen; `enthaelt(Instant)` verwendet das halb offene Intervall `[beginn, ende)`. Gib Happy-Path-, Boundary- und Negative-Tests mit sprechenden deutschen Methodennamen an. Entwickle außerdem negative Tests für eine bewusst vereinfachte E-Mail-Formatvalidierung einschließlich Leerzeichen, `@`, Domain-Punkten, doppelten Punkten und fehlenden Werten. Diskutiere, welche Fälle redundant oder fachlich unzulässig wären.

## Generierte Ideen und Bewertung

| Testidee | Bewertung | Umsetzung |
|---|---|---|
| Gültiges Zeitfenster und innerer Zeitpunkt | Hilfreich | Direkt übernommen |
| Ende vor Beginn, Ende gleich Beginn | Hilfreich | Getrennt übernommen; unterschiedliche Grenzfehler |
| Beginn inklusiv und Ende exklusiv | Besonders wichtig | Je eigener JUnit-Test, zusätzlich Nanosekunden-Grenzfall |
| Ungültige Kalenderdaten mit Regex prüfen | Nicht sinnvoll | Verworfen: `Instant` / `java.time` statt Regex |
| Jedes denkbare E-Mail-Format nach RFC vollständig per Regex abdecken | Nicht realistisch | Reduziert auf dokumentierte Teilmenge; keine Zustellungs-/Eigentumsbehauptung |
| Nullwerte in Konstruktor und `enthaelt` | Nötige Ergänzung | Explizit hinzugefügt |
| Eine E-Mail-Adresse als Nachweis der realen Bürgeridentität verwenden | Fachlich falsch | Abgelehnt; E-Mail-Format/Bestätigung ≠ Identitäts-/Wohnsitzprüfung |

## Regex und technische Kontrolle

In `EmailAdresse.java` ist die Lesbarkeit wichtiger als eine angeblich vollständige RFC-Validierung:

```java
private static final Pattern MUSTER = Pattern.compile(
    "^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(?:\\.[A-Za-z0-9-]+)+$"
);
```

Zusätzliche Java-Prüfungen begrenzen die Länge (254 Zeichen insgesamt, 64 lokal, 63 je Domain-Label), verhindern einen führenden oder abschließenden Punkt im lokalen Teil, `..` und bindestrichumrandete Domain-Labels. Der Wert wird zur einfachen Dublettenbehandlung klein geschrieben; internationale Domainnamen, zitierte lokale Teile und alle RFC-Sonderfälle bleiben bewusst außen vor. `Instant.parse` ist kein Regex-Ersatz: Es wandelt Zeitangaben standardisiert in einen eindeutigen Zeitpunkt um.

## JUnit-Testsuite

Die Tests befinden sich **nicht** als Codeblock allein im Dokument, sondern als echte Dateien unter `src/test/java/de/evote`: `AbstimmungszeitraumTest`, `EmailAdresseTest`, `AbstimmungTest`, `NutzerServiceTest`, `StimmabgabeApplicationServiceTest`, `ErgebnisServiceTest` und `EndToEndTest`. Gemeinsame Fixierung der Zeit und Repository-Isolation erfolgen über `TestSzenario`; es gibt keine externen Dienste und keine Abhängigkeit von der aktuellen Systemuhr in diesen Tests.

### Abgabefassung Aufgabe 2 (7 Sätze)

Für die erste TDD-Phase wurden mit LLM-Unterstützung Testfälle für `Abstimmungszeitraum` und die vereinfachte E-Mail-Validierung entworfen. Die Vorschläge zu gültigen Eingaben, umgekehrten Zeitgrenzen und leeren Werten waren sinnvoll und wurden übernommen. Besonders wichtig waren Tests, welche den Beginn des Abstimmungszeitraums inklusive und dessen Ende exklusiv behandeln. Ergänzt wurden Nullwertprüfungen, Prüfungen im Nanosekundenbereich und negative E-Mail-Fälle wie doppelte Punkte oder Leerzeichen. Den Vorschlag, Kalenderzeiten mit Regex zu validieren, haben wir verworfen und dafür die Java-Zeitbibliothek verwendet. Auch eine vollständige RFC-Validierung oder die Gleichsetzung einer gültigen E-Mail mit einer nachgewiesenen Bürgeridentität wurden bewusst nicht behauptet. Die finalen Testfälle liegen als JUnit-5-Tests unter `src/test/java` und decken zusätzlich zentrale Regeln der Abstimmungs- und Stimmabgabeprozesse ab.

---

# Aufgabe 3 – Implementierung der Domänenlogik mit LLM-Pair-Programming (TDD Schritt 2)

## Implementierter Code und Architektur

Die Implementierung orientiert sich an der fachlichen DDD-Trennung aus Übung 3:

- **Nutzerverwaltung:** `Nutzer` (abstrakt), `Buerger`, `Administrator`, `EmailAdresse`, `NutzerService`, `NutzerRepository`, `PasswortHashDienst` und ein PBKDF2-Adapter.
- **Abstimmungsverwaltung:** `Abstimmung` (Aggregate Root) mit `ENTWURF`, `AKTIV`, `GESCHLOSSEN`, `Abstimmungsoption`, `Abstimmungszeitraum`, `AbstimmungService` und `AbstimmungRepository`.
- **Stimmabgabe:** `Teilnahme` (Bürger- und Abstimmungs-ID) und `Stimmzettel` (nur Abstimmungs- und Options-ID), `StimmabgabeApplicationService`, `StimmabgabeRepository`.
- **Ergebnisauswertung:** `ErgebnisBerechnungsService`, immutable `Abstimmungsergebnis`, `ErgebnisService`, `ErgebnisRepository`.
- **Übergreifend:** `DomaenenAusnahme`, `TransaktionsGrenze`, `DomainEvent`, `EventPublisher`, vier Event-Records.

Die `Abstimmung` ist ausdrücklich für Zustandswechsel und das Prüfen ihrer eigenen Optionen zuständig; die Application Services laden Daten, prüfen identifizierte Rollen, koordinieren Ports und geben Events aus. `StimmabgabeApplicationService` erzeugt eine `Teilnahme` und einen Stimmzettel nur nach erfolgreicher Berechtigungs-, Zeitraum- und Optionsprüfung. Die Persistenzinvariante wird erneut im `StimmabgabeRepository.speichereAtomar` geprüft, sodass eine reine Vorab-Duplikatprüfung nicht die einzige Sicherheitslinie bleibt. Im Muster benutzen die relevanten Application Services **dieselbe** `InMemoryTransaktionsGrenze`, damit ein Schließvorgang und eine Stimmabgabe in derselben JVM nicht unkoordiniert ineinandergreifen. Für eine echte Datenbank müsste diese Abstraktion durch eine ACID-Transaktion mit Unique-Constraint und geeigneter Statusprüfung ersetzt werden.

## Eingesetzte Advanced-Java-Techniken

| Java-Technik | Konkreter Einsatz | Begründung |
|---|---|---|
| **Records** | `Abstimmungszeitraum`, `Teilnahme`, `Stimmzettel`, `Abstimmungsergebnis`, vier Events | Kompakte wertorientierte unveränderliche Daten; Entity-Identität weiterhin durch IDs |
| **Optional** | Repository-Rückgaben wie `findeNachId` | Fehlende Daten werden ausdrücklich behandelt statt Null durchzureichen |
| **Streams, Lambdas** | `groupingBy`/`counting`, Summierung, Optionsprüfung | Lesbare deklarative Berechnung; keine erzwungenen Streams in jeder Methode |
| **Generics** | `TransaktionsGrenze.<T> ausfuehren(Supplier<T>)` | Typgerechte Transaktionsgrenze ohne `Object`-Casts |
| **`java.time` / Clock** | Zeitprüfung mit `Instant`, injizierte `Clock` | Eindeutige Zeitregeln und deterministische Tests |
| **Dependency Injection ohne Framework** | Konstruktoren der vier Services | Isolierte Tests mit alternativen Repositories möglich |
| **Exceptions** | `DomaenenAusnahme`, `IllegalArgumentException`, `NullPointerException` | Unzulässige Geschäftsprozesse werden sichtbar zurückgewiesen |

## LLM-Pair-Programming und Qualitätsreview

**Konkrete Arbeitsanweisung für die erste Codefassung:**

> Implementiere die im eVote-DDD-Modell festgelegten Klassen und Repository-Ports in Java 21. Erhalte die deutschen Fachbegriffe, prüfe alle Invarianten in den Fachobjekten und verwende bei Speicherung einen gemeinsamen Konsistenzbereich. Erzeuge kein Event bei einer fachlich abgelehnten Operation. Verwende Records dort, wo Werte unveränderlich sind; schlage Alternativen zu Streams vor, wenn ein einfacher Kontrollfluss klarer ist. Implementiere keine unbewiesene Anonymitätsgarantie und kein Microservice-Framework.

**Qualitätsreview-Prompt:**

> Prüfe die eVote-Implementierung auf DDD-Abhängigkeiten, ungeschützte Statuswechsel, Race Conditions bei `hatTeilgenommen()`, aus Versehen veröffentlichte Ergebnisse, mögliche Datenkorrelation und doppelte Identitäten. Markiere getrennt: fachliche Fehler, Testlücken, Code-Smells und bewusst offengelassene Produktionsanforderungen. Schlage gezielte Tests vor und vermeide einen unnötigen Komplettumbau.

Die Lösung nutzt `record` bei unveränderlichen Wertobjekten, aber die Aggregate Root bleibt eine normale Klasse, weil sie fachliche Zustandswechsel kapseln muss. `Optional` wird an Repository-Grenzen verwendet, nicht als Ersatz für jede einfache Bedingung. Die Stimmenzählung wird aus tatsächlich gespeicherten `Stimmzettel`-Objekten berechnet und nicht aus einem flüchtigen Ereignisprotokoll. Ein kritischer Reviewpunkt war die Trennung von `Teilnahme` und `Stimmzettel`, einschließlich der Entfernung eines zusätzlichen Zeitstempels aus dem Stimmzettel; trotzdem wird keine echte Anonymität behauptet. Der Demo-Event-Publisher speichert die Events im Speicher, aber er implementiert weder transaktionale Outbox noch garantierte Zustellung. **Nachweisgrenze:** Ein separat belegter RED-Lauf liegt für die nachträglich ergänzte ID-Duplikatregel vor; eine vollständige historische TDD-Abfolge für alle 57 Tests wird nicht behauptet.

### Abgabefassung Aufgabe 3 (11 Sätze)

Mit LLM-Unterstützung wurde das DDD-Modell aus Übung 3 in Java-21-Klassen und Application Services überführt. Der erste Schwerpunkt lag auf `Abstimmungszeitraum`, `Abstimmungsoption` und der Aggregate Root `Abstimmung`. Die Geschäftsregeln für Start, Abschluss, Optionszuordnung und gültige Zeitpunkte verbleiben innerhalb der Domänenobjekte. `NutzerService`, `AbstimmungService`, `StimmabgabeApplicationService` und `ErgebnisService` koordinieren dagegen die Anwendungsfälle über definierte Repository-Schnittstellen. Besonders hilfreich waren Vorschläge zu Java-Records für unveränderliche Daten, `Optional` an Repository-Grenzen sowie Streams bei der Stimmenzählung. Mit einer injizierten `Clock` konnten die Zeitregeln ohne Abhängigkeit von der realen Uhr getestet werden. Die vom LLM vorgeschlagene einfache Vorabprüfung auf doppelte Stimmen wurde bewusst durch eine atomare Repository-Operation ergänzt. Die Speicherung von `Teilnahme` und `Stimmzettel` wird im In-Memory-Prototyp durch eine gemeinsame Transaktionsgrenze koordiniert. Der Event-Publisher erzeugt `StimmeAbgegeben` erst nach erfolgreichem Speichern und enthält keine direkte Bürger- oder Options-ID. Unnötige Microservices und eine komplexe externe Event-Infrastruktur wurden wegen ihres Aufwands nicht übernommen. Ein weiterer Review ergab verbleibende Grenzen bei echter Persistenz, Sessions, Event-Zustellung und Wahlgeheimnis, die für spätere Übungen dokumentiert wurden.

---

# Aufgabe 4 – Tests erweitern und refaktorisieren (TDD Schritt 3)

## Tatsächlich dokumentierter Red–Green–Refactor-Schritt

Im Zuge der Qualitätssicherung wurde ein konkreter bisher nicht abgedeckter Fehler entdeckt: `NutzerService.registriereBuerger()` prüfte ursprünglich doppelte E-Mail-Adressen, aber keine **doppelte Nutzer-ID** mit einer anderen Adresse. Der neue Test `doppelteNutzerIdMitAndererEmailWirdAbgelehnt()` wurde **vor** der dazugehörigen Korrektur hinzugefügt. Der lokale Testlauf zeigte **57 ausgeführte Tests und 1 Fehler**; der Test erwartete die Ablehnung, während die alte Implementierung die ID wiederverwendete. Anschließend wurde die Prüfung innerhalb der bestehenden Transaktionsgrenze ergänzt. Mit dieser Änderung bestand derselbe lokale Testsatz mit **57 erfolgreich ausgeführten Tests und 0 Fehlern**. Danach wurde der ungenutzte Import aus dem Hash-Dienst entfernt und erneut erfolgreich kompiliert und getestet. Die lokalen RED- und GREEN-Logs sind unter `docs/testnachweise/` enthalten.

## Weitere berücksichtigte Grenz- und Fehlerfälle

- Zeitfenster: Beginn inklusive, Ende exklusiv, gleiche Endpunkte, Nanosekunden-Grenzen, fehlende Werte.
- Aggregate Root: Start ohne zwei Optionen, ungültige/fremde Option, Änderung nach Start, wiederholter Start, Schließen aus Entwurf.
- Identität: unverifizierter Bürger, falscher Rolle, nicht registrierter Bürger, doppelte E-Mail und Nutzer-ID.
- Konkurrenz: zwei gleichzeitige Aufrufe für dieselbe Bürger-/Abstimmungs-ID – exakt ein Erfolg innerhalb derselben JVM.
- Ergebnis: fehlende Freigabe, fehlende Berechnung, fremde/störende Options-ID, doppelte Veröffentlichung.
- Event-System: kein Event für abgelehnte Zweitstimme, sequentielle Reihenfolge aller vier Events bei erfolgreichem Ablauf.

## Refactoring-Bewertung

| Vorschlag | Status | Grund |
|---|---|---|
| Zeitlogik im `Abstimmungszeitraum` statt Services duplizieren | Umgesetzt | Fachregel an einer Stelle |
| Fremde Option vor dem Speichern über Aggregate Root prüfen | Umgesetzt | Schützt die fachliche Konsistenz |
| `Clock` injizieren statt `Instant.now()` in Tests | Umgesetzt | Zeitstabile Tests |
| Ergebnis-Gesamtzahl ableiten statt separat schreiben | Umgesetzt | Verhindert auseinanderlaufende Zählwerte |
| Streams und Generics pauschal in jede Methode einbauen | Abgelehnt | Schadet teils der Lesbarkeit |
| Repositories sofort gegen SQL/JPA austauschen | Vertagt | Übung 5 erlaubt vorerst In-Memory und fordert zuerst Metriken/Frontend |

### Abgabefassung Aufgabe 4 (6 Sätze)

Die Tests wurden um Grenzzeitpunkte, ungültige Optionen, doppelte Stimmabgaben, unberechtigte Nutzer und gleichzeitig eintreffende Anfragen erweitert. Im LLM-Review wurde außerdem erkannt, dass sich unter derselben Nutzer-ID ursprünglich ein weiteres Konto anlegen ließ. Dafür wurde zunächst ein fehlschlagender Test geschrieben und die doppelte ID anschließend innerhalb der bestehenden Transaktionsgrenze abgefangen. Einfache Refactorings wie das Entfernen eines ungenutzten Imports und die Zentralisierung von Zeit- und Zustandsregeln verbesserten die Lesbarkeit, ohne das Fachverhalten zu verändern. Die pauschale Umstellung jeder Methode auf Streams oder eine vorzeitige SQL-/Microservice-Migration wurde als unnötige Komplexität abgelehnt. Nach der Korrektur bestanden alle 57 Testmethoden in der lokalen JUnit-kompatiblen Prüfumgebung; die unabhängige Bestätigung per echtem Maven-/JUnit-Lauf steht noch aus.

---

# Aufgabe 5 – Modularität und CI/CD sicherstellen

## Schichten und Abhängigkeiten

```text
ui/ (für Übung 5 geplant)
         |
         v
application/  ---> Repository-Ports (domain/*)
         |                    ^
         v                    | implementiert
       domain/         infrastructure/
         ^                    |
         +---- JUnit-Tests ---+
```

Jeder Fachkontext hat einen eigenen Bereich unter `domain/`; Application Services dürfen mehrere Kontexte orchestrieren, verändern aber deren interne Zustandsregeln nicht direkt. Die konkrete Speicherung ist in `infrastructure/` getrennt. Das erlaubt austauschbare Test-Doubles, die Übergabe an einen späteren Datenbankadapter und einen verifizierbaren Build.

## CI-Datei und Ausführung

Die Datei `.github/workflows/maven-ci.yml` wird auf **Push** und **Pull Request** aktiviert und führt mit `actions/setup-java` ein Temurin-JDK 21 aus. `mvn --batch-mode --no-transfer-progress clean verify` kompiliert die Anwendung und führt über Maven Surefire die JUnit-5-Tests aus. Der Workflow lädt selbst bei Fehlern vorhandene Surefire-Testreports hoch. Es gibt bewusst **keinen automatischen Produktions-Deploy-Schritt**. Für den Team-Workflow muss der PR vor Merge einen **grünen** CI-Lauf erhalten; bei Bedarf Branch-Protection in GitHub aktivieren. Die Datei ist vorhanden, aber die tatsächliche Durchführung im Team-Repository wurde hier **nicht** behauptet.

### Abgabefassung Aufgabe 5 (9 Sätze)

Die Implementierung folgt weiterhin einem modularen Monolithen mit vier fachlichen Bounded Contexts. Die Klassen der Domäne liegen getrennt von Application Services und technischen Infrastrukturadaptern. Die Anwendung verwendet Repository-Interfaces, sodass Speicherimplementierungen austauschbar und Fachtests ohne Datenbank möglich sind. Alle Services erhalten benötigte Abhängigkeiten über Konstruktoren, was gezielte Unit-Tests erleichtert. Für konkurrierende Stimmabgaben und Abschlüsse wird im In-Memory-Prototyp dieselbe Transaktionsgrenze verwendet. Die 57 JUnit-Testmethoden liegen im Maven-Standardverzeichnis `src/test/java`. Der GitHub-Actions-Workflow startet bei Push und Pull Request, richtet Java 21 ein und führt `mvn clean verify` aus. Surefire-Testberichte werden im CI-Lauf als Artefakt bereitgestellt, sofern sie erzeugt wurden. Die CI-Konfiguration ist enthalten, ihr erfolgreicher Lauf im realen Team-Repository muss jedoch noch überprüft und mit einem GitHub-Actions-Screenshot oder Run-Link dokumentiert werden.

---

# Aufgabe 6 – Kritische Reflexion zu TDD, DDD und LLMs

### Musterreflexion (Etwa 13 Sätze)

TDD zwingt uns, fachliche Erwartungen vor einer Implementierungsänderung ausdrücklich zu formulieren. Besonders bei der Einmaligkeit von Stimmen und den Grenzen des Abstimmungszeitraums ist das nützlich, weil bereits kleine Fehler die Ergebnisse verfälschen können. Der bewusst erzeugte RED-Lauf für doppelte Nutzer-IDs zeigte, dass ein fehlender Test eine zuvor übersehene Regelverletzung sichtbar machen kann. Gleichzeitig kosten aussagekräftige Testdaten, die Isolation der Repositories und die Behandlung von Konkurrenzfällen zusätzliche Entwicklungszeit. DDD erleichtert die Zusammenarbeit, weil Begriffe wie `Abstimmung`, `Teilnahme` und `Stimmzettel eindeutig definiert sind. Die Abgrenzung der vier Bounded Contexts verhindert, dass alle Geschäftsregeln in einer großen Serviceklasse vermischt werden. Eine Schwierigkeit besteht darin, übergreifende Abläufe zu koordinieren, ohne die Verantwortlichkeiten der Aggregate aufzulösen. Das LLM hat insbesondere bei Testideen, Fehlerfallanalysen, alternativen Java-Implementierungen und Architektur-Reviews geholfen. Seine Ergebnisse waren jedoch nicht automatisch korrekt oder für unser Projekt angemessen, beispielsweise bei Vorschlägen für zu komplexe Infrastruktur oder unzureichende Duplikatprüfungen. Wir haben deshalb die fachlichen Entscheidungen aus Übung 3 als verbindliche Grundlage behandelt und neue Vorschläge begründet angenommen, abgelehnt oder vertagt. Den generierten Code haben wir durch Lesen, Kompilieren, Ausführen der Demo und das Prüfen der erwarteten Testreaktionen kontrolliert. Für fachlich kritische Sicherheitsgarantien, Rechtsfragen und einen realen Wahlbetrieb reicht eine LLM-Antwort ohne unabhängige Prüfung nicht aus. Insgesamt ist der LLM-Einsatz für Ideengenerierung und Reviews hilfreich, während Architekturverantwortung, fachliche Freigabe, echte Integrationstests und Sicherheitsnachweise beim Entwicklungsteam verbleiben.

---
