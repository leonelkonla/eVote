# Übungsblatt 02 – CI/CD-Pipeline im Projekt eVote

## 1. Einführung und Teamdiskussion zu CI/CD

Für das Projekt ist diese Prinzip wichtig, weil wir ein Team sind, in dem jeder parallel an Domain-Klassen (z. B. `Abstimmung`, `Stimmzettel`, `Abstimmungsergebnis`) arbeitet. Änderungen an einer Klasse können andere Komponenten oder Geschäftsregeln beeinflussen. Automatisierte Builds und Tests verringern das Risiko, dass unbemerkt nicht kompilierbarer Code oder bekannte Regressionen in `main` gelangen. Es ist notwendig zu merken: `´Eine grüne Pipeline beweist allerdings keine vollständige Sicherheit und keine fachliche Fehlerfreiheit`.

**Vorgeschlagene gemeinsame Diskussionsresultate – vom Team bestätigen:**

- Wir nutzen kurze Entwicklungszyklen mit regelmäßigen Pushes und Pull Requests.
- Jeder Pull Request soll vor dem Merge automatisch gebaut und getestet werden.
- Das Team behandelt einen fehlgeschlagenen CI-Check als Grund, den Merge zunächst nicht durchzuführen.
- Reviews bleiben zusätzlich zu automatisierten Tests verpflichtend.
- Ein automatisches Deployment ist aktuell nicht notwendig; zunächst wird Continuous Integration zuverlässig umgesetzt.

## 2. Werkzeugwahl und Begründung

Wir verwenden **GitHub Actions**, weil das gemeinsame Projekt bereits auf GitHub liegt und Pull Requests sowie erforderliche Statuschecks dort direkt mit CI verknüpft werden können. Die Pipeline wird deklarativ als YAML-Datei versioniert (`.github/workflows/maven-ci.yml`), sodass Änderungen am Buildprozess im Repository nachvollziehbar sind. Für das bestehende Java-Projekt übernimmt **Maven** den Build und **JUnit 5** die Testausführung. Ein zusätzlicher selbst administrierter CI-Server wie Jenkins ist hierfür nicht erforderlich.

**Technische Basis:** Java 25, Maven, Eclipse, JUnit 5.14.4, Maven Compiler Plugin 3.14.1 und Maven Surefire Plugin 3.5.6

## 3. Aufbau der CI-Pipeline

**Workflow-Datei:** `.github/workflows/maven-ci.yml`  
**Job-Kennung:** `build-and-test` (diese Kennung ist für den erforderlichen Statuscheck relevant)

**Geplanter beziehungsweise gemäß Projektbericht eingerichteter Ablauf:**

1. Ein `push` und`pull_request` löst die Pipeline aus.
2. GitHub Actions checkt den betroffenen Projektstand aus.
3. Der Runner richtet Java 25 (Temurin) ein; optional wird der Maven-Abhängigkeitscache genutzt.
4. Maven führt `mvn -B clean verify` aus: Bereinigung, Kompilierung, Tests und JAR-Erstellung.
5. GitHub zeigt den Status des Jobs; fehlgeschlagene Kompilierung oder Tests führen zu einem fehlgeschlagenen Check.
6. Optional können Surefire-Testberichte als Workflow-Artefakt gespeichert werden.

Der Workflow wird nicht durch einen rein lokalen `git commit` gestartet, sondern durch konfigurierte GitHub-Ereignisse nach der Übertragung bzw. in einem Pull Request. Die konkrete aktuelle YAML-Datei im Repository muss mit diesem Ablauf abgeglichen werden.

## 4. Tests und dokumentierte lokale Ergebnisse

Im Projekt sind mehrere Unit-Testklassen für die Domain vorhanden, darunter `AbstimmungTest`, `AbstimmungsergebnisTest`, `AbstimmungsoptionTest`, `AbstimmungszeitraumTest`, `ErgebnisBerechnungsServiceTest` , `StimmzettelTest`, usw.

**Nachweis vom 08.12.2026 von `leonel`, Befehl `mvn -B clean verify`:**

| Testklasse | Ausgeführte Tests | Fehler |
|---|---:|---:|
| `AbstimmungsergebnisTest` | 13 | 0 |
| `AbstimmungsoptionTest` | 1 | 0 |
| `AbstimmungszeitraumTest` | 4 | 0 |
| `AbstimmungTest` | 11 | 0 |
| `ErgebnisBerechnungsServiceTest` | 11 | 0 |
| `StimmzettelTest` | 1 | 0 |
| **Gesamt** | **41** | **0** |

**Ergebnis:** `BUILD SUCCESS`. Maven kompilierte 13 Quelldateien und 8 Test-Quelldateien und erstellte `target/evote-1.0-SNAPSHOT.jar`.

**Abgrenzung:** `BuergerTest.java` und `TeilnahmeTest.java` waren leer beziehungsweise noch nicht implementiert und enthalten deshalb noch keine auszuführenden Tests.

## 5. Branching und Pull Requests

Das Team arbeitet in eigenen Entwicklungsbranches. Der Branch `leonel` dient den aktuellen Arbeiten; `main` ist die stabile Hauptversion. Änderungen werden per Pull Request eingereicht und erst nach Code-Review sowie bestandenen CI-Checks gemerged.

 `main` u. a. wurde folgende Regeln konfiguriert: Pull-Request-Pflicht, mindestens eine Freigabe, erforderlicher Statuscheck `build-and-test`, aktueller Branch-Stand, abgeschlossene Konversationen und kein Force-Push. **Die tatsächliche Speicherung und Wirksamkeit der Regeln müssen im nächsten PR bestätigt werden.** Ein CI-Workflow allein verhindert keinen Merge; das leistet erst die entsprechende GitHub-Branch-Protection bzw. ein Ruleset.

**Praktischer Nachweis vor Abgabe:** 

`Unterlage "Screenshot des Pull Requests 01" in docs ziehen`

## 6. Deployment-Konzept (CD – noch nicht implementiert)

Die zweite Übung verlangt noch keine produktive automatische Bereitstellung. Ein sinnvoller zukünftiger Ablauf für eVote wäre:

1. GitHub Actions führt auf Pull Requests Build und Tests aus.
2. Ein erfolgreich geprüfter und genehmigter Stand wird nach `main` gemerged.
3. Für eine spätere Webanwendung wird ein deploybares Paket oder Container-Image erzeugt.
4. Das Artefakt wird in eine **Staging-Umgebung** übertragen und dort mit zusätzlichen Integrationstests überprüft.
5. Eine manuelle Freigabe ermöglicht die Veröffentlichung in Produktion (**Continuous Delivery**). Erst später könnte dieser letzte Schritt automatisiert werden (**Continuous Deployment**).

**Mögliche Plattformen:** Ein verwalteter Hostingdienst reduziert den Betriebsaufwand, kann aber Kosten und Anbieterabhängigkeit verursachen. Ein eigener Server mit Containern gibt mehr Kontrolle, benötigt jedoch Betrieb, Updates und Sicherheitsmaßnahmen. GitHub Pages eignet sich nur für ein statisches Frontend und nicht für den Betrieb eines Java-Backends.

Da eVote ein Abstimmungssystem ist, benötigen echte öffentliche Einsätze außerdem belastbare Authentifizierung, Datenschutz, Berechtigungsprüfung, Schutz vor mehrfacher Stimmabgabe, Auditierung und umfassendere Sicherheitsprüfungen. Diese Eigenschaften werden durch einen grünen Maven-Build nicht gewährleistet.

## 7. Bonus und mögliche Erweiterungen

Als sinnvolle erste Ergänzung können die von Maven Surefire erzeugten Berichte (`target/surefire-reports/`) bei jedem CI-Lauf hochgeladen werden. Für die spätere Übung zu Codequalität können JaCoCo (Testabdeckung) und statische Codeanalyse folgen. Diese Erweiterungen sind für die Erfüllung der Pflichtanforderungen von Übung 2 nicht zwingend nötig.

## 8. Fazit und Reflexion

Die bisherige Arbeit zeigt, dass unser Projekt sich mit einer zentralen Maven-Konfiguration reproduzierbar lokal bauen und automatisiert testen lässt. Die Trennung von Domain und weiteren Architekturschichten unterstützt isolierte Tests. Die CI-Pipeline soll diesen lokalen Qualitätscheck bei GitHub-Ereignissen für das gesamte Team automatisieren. Die offene Aufgabe ist nicht eine neue fachliche Implementierung, sondern der Nachweis eines erfolgreichen GitHub-Actions-Laufs und eines tatsächlich geschützten Pull-Request-Workflows. Durch die Automatisierung sinkt die Gefahr vergessener Tests, während Reviews und gezielte zusätzliche Tests weiterhin notwendig bleiben.

