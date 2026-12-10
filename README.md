# eVote – Online-Abstimmungssystem

![Java](https://img.shields.io/badge/Java-25-orange)
![Maven](https://img.shields.io/badge/Build-Maven-blue)
![JUnit](https://img.shields.io/badge/Testing-JUnit%205-green)
![Architecture](https://img.shields.io/badge/Architecture-Hexagonal-purple)
[![Maven CI](https://github.com/leonelkonla/eVote/actions/workflows/maven-ci.yml/badge.svg?branch=main)](https://github.com/leonelkonla/eVote/actions/workflows/maven-ci.yml)

**Semesterprojekt im Modul Moderne Softwareentwicklung**

---

## Inhaltsverzeichnis

- [Projektbeschreibung](#projektbeschreibung)
- [Funktionale Anforderungen](#funktionale-anforderungen)
- [Technologien](#technologien)
- [Softwarearchitektur](#softwarearchitektur)
- [Projektstruktur](#projektstruktur)
- [Installation und Einrichtung](#installation-und-einrichtung)
- [Build und Tests](#build-und-tests)
- [Continuous Integration (CI)](#continuous-integration-ci)
- [Entwicklung und Zusammenarbeit](#entwicklung-und-zusammenarbeit)
- [Git-Grundlagen](#git-grundlagen)
- [Dokumentation](#dokumentation)
- [Projektstatus](#projektstatus)
- [Beitrag im Team](#beitrag-im-team)

---

## Projektbeschreibung

**eVote** ist ein Online-Abstimmungssystem für Bürgerbefragungen, das im Rahmen des Moduls Moderne Softwareentwicklung als Java-Anwendung entwickelt wird.

Ziel des Projekts ist die Entwicklung einer sicheren und benutzerfreundlichen Plattform, auf der Bürger über städtische Entscheidungen oder Projekte abstimmen können.

Neben der fachlichen Implementierung liegt der Schwerpunkt auf der praktischen Anwendung moderner Softwareentwicklungsmethoden:

- Domain-Driven Design (DDD)
- Hexagonale Architektur (Ports & Adapters)
- Modularer Monolith
- Objektorientierte Softwareentwicklung
- Automatisierte Softwaretests
- Versionsverwaltung mit Git
- Continuous Integration (CI)
- Kollaborative Softwareentwicklung mit GitHub

## Funktionale Anforderungen

Die folgenden funktionalen Anforderungen wurden im Rahmen des Kurses vorgegeben und bilden die Grundlage für die Entwicklung von eVote.

| Nr. | Anforderung | Beschreibung |
|---|---|---|
| FA-01 | Nutzerregistrierung und Authentifizierung | Registrierung von Bürgern mit gesicherter Authentifizierung, beispielsweise durch E-Mail-Bestätigung oder Zwei-Faktor-Authentifizierung. |
| FA-02 | Abstimmungsübersicht | Bürger können aktuelle Abstimmungen einschließlich Beschreibung und Frist einsehen. |
| FA-03 | Abstimmungsmechanismus | Bürger können an Abstimmungen teilnehmen und ihre Stimme abgeben. |
| FA-04 | Ergebnisübersicht | Nach Abschluss einer Abstimmung können Bürger die Ergebnisse einsehen. |
| FA-05 | Abstimmungssicherheit | Es muss sichergestellt werden, dass jeder Bürger pro Abstimmung nur einmal abstimmen kann, beispielsweise durch eine eindeutige Kennung. |

Diese Anforderungen beschreiben den angestrebten Funktionsumfang und sind nicht automatisch als vollständig implementiert zu verstehen.

## Technologien

| Technologie | Version bzw. Werkzeug | Verwendung |
|---|---|---|
| Programmiersprache | Java 25 | Implementierung der Anwendung |
| Entwicklungsumgebung | Eclipse IDE | Entwicklung und Debugging |
| Build-Management | Apache Maven | Abhängigkeiten, Kompilierung und Build |
| Testframework | JUnit 5.14.4 | Automatisierte Softwaretests |
| Versionsverwaltung | Git | Verwaltung der Entwicklungshistorie |
| Kollaborationsplattform | GitHub | Repository, Pull Requests und Zusammenarbeit |
| Continuous Integration | GitHub Actions | Automatisierte Build- und Testprüfungen |
| Modellierung | UML | Modellierung und Dokumentation der Software |

## Softwarearchitektur

### Architekturkonzept

Für eVote verwenden wir einen modularen Monolithen mit einer DDD-orientierten Architektur.

Die Anwendung orientiert sich am Ports-&-Adapters-Prinzip der hexagonalen Architektur und wird in vier zentrale Bereiche gegliedert:

- Domain
- Application
- Infrastructure
- UI

Die fachliche Domäne bildet den Kern der Anwendung. Technische Implementierungsdetails sollen von der Fachlogik getrennt werden.

Repository-Schnittstellen dienen als Ports zur Entkopplung der Fachlogik von der technischen Datenspeicherung.

### Verantwortlichkeiten

| Bereich | Verantwortung | Beispiel in eVote |
|---|---|---|
| UI | Darstellung von Informationen und Entgegennahme von Benutzeraktionen | Bürger wählt eine Abstimmungsoption aus. |
| Application | Koordination der Anwendungsfälle | Koordination einer Stimmabgabe. |
| Domain | Fachliche Objekte, Geschäftsregeln und Domänenlogik | Eine Abstimmung prüft ihren fachlichen Zustand. |
| Infrastructure | Technische Implementierungen und externe Schnittstellen | Speicherung von Abstimmungen und Teilnahmen. |

Die Qualitätssicherung erfolgt bereichsübergreifend durch automatisierte Tests und Continuous Integration. Sie stellt keine eigenständige fachliche Architekturschicht dar.

### Abhängigkeitsprinzip

Die Abhängigkeiten sollen grundsätzlich zum fachlichen Kern der Anwendung gerichtet sein.

- Die Domain bleibt unabhängig von konkreten technischen Implementierungen.
- Die Application koordiniert fachliche Anwendungsfälle.
- Die Infrastructure implementiert technische Adapter.
- Die UI interagiert mit der Anwendung über definierte Schnittstellen.

### Architekturdiagramm

![Hexagonale Architektur](docs/Diagramme/Hexagonale%20Architektur.png)

Weitere Architekturmodelle befinden sich im Dokumentationsverzeichnis.

## Projektstruktur

Das Projekt verwendet die standardisierte Maven-Verzeichnisstruktur.

```text
eVote/
├── .github/
│   └── workflows/
│       └── maven-ci.yml
│
├── docs/
│   ├── Diagramme/
│   └── Übungsblätter/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── de/evote/
│   │   │       ├── domain/
│   │   │       ├── application/
│   │   │       ├── infrastructure/
│   │   │       └── ui/
│   │   └── resources/
│   │
│   └── test/
│       ├── java/
│       │   └── de/evote/
│       │       ├── domain/
│       │       ├── application/
│       │       ├── infrastructure/
│       │       ├── ui/
│       │       └── integration/
│       └── resources/
│
├── .gitignore
├── pom.xml
└── README.md
```

Die Darstellung beschreibt die angestrebte Projektstruktur. Noch nicht implementierte oder leere Packages und Verzeichnisse erscheinen gegebenenfalls nicht auf GitHub, da Git keine leeren Verzeichnisse versioniert.

### Verzeichnisübersicht

| Verzeichnis oder Datei | Beschreibung |
|---|---|
| `src/main/java` | Java-Quellcode der Anwendung |
| `src/main/resources` | Ressourcen der Anwendung |
| `src/test/java` | Automatisierte Java-Tests |
| `src/test/resources` | Ressourcen für Tests |
| `docs/Diagramme` | Architektur- und UML-Diagramme |
| `docs/Übungsblätter` | Dokumentation der Übungsaufgaben |
| `.github/workflows` | GitHub-Actions-Workflows |
| `.gitignore` | Regeln für nicht zu versionierende Dateien |
| `pom.xml` | Zentrale Maven-Projektkonfiguration |
| `README.md` | Zentrale Projektdokumentation |

### Package-Struktur

| Package | Verantwortung |
|---|---|
| `de.evote.domain` | Fachliche Objekte, Domänenservices, Geschäftsregeln und Domänenereignisse |
| `de.evote.application` | Anwendungsfälle und Koordination der Fachlogik |
| `de.evote.infrastructure` | Technische Adapter und Implementierungen |
| `de.evote.ui` | Benutzerschnittstellen |

Die Test-Packages orientieren sich an der Struktur des produktiven Quellcodes. Übergreifende Integrationstests können im Package `de.evote.integration` organisiert werden.

### Lokale Dateien

Folgende Dateien und Verzeichnisse werden nicht versioniert:

- `.project`
- `.classpath`
- `.settings/`
- `target/`
- `bin/`
- Kompilierte Java-Dateien
- Logdateien
- Ausgewählte persönliche Notizen

Die entsprechenden Regeln werden zentral in der `.gitignore` verwaltet.

## Installation und Einrichtung

### Voraussetzungen

Für die lokale Entwicklung werden folgende Werkzeuge benötigt:

- Java Development Kit (JDK) 25
- Apache Maven
- Git
- Eclipse IDE oder eine vergleichbare Java-Entwicklungsumgebung
- Zugriff auf das GitHub-Repository

Die Installation kann über folgende Befehle überprüft werden:

```bash
java -version
javac -version
mvn -version
git --version
```

### Repository klonen

```bash
git clone https://github.com/leonelkonla/eVote.git
cd eVote
```

### Projekt in Eclipse importieren

1. Eclipse starten.
2. `File > Import` auswählen.
3. `Maven > Existing Maven Projects` auswählen.
4. Das Hauptverzeichnis des geklonten eVote-Repositorys auswählen.
5. Die zentrale `pom.xml` auswählen.
6. Den Import mit `Finish` abschließen.
7. Sicherstellen, dass Java 25 als JDK konfiguriert ist.

Das Projekt wird als Maven-Projekt importiert. Lokale Eclipse-Konfigurationsdateien können dabei automatisch erzeugt werden.

## Build und Tests

Maven übernimmt die Verwaltung der Abhängigkeiten, die Kompilierung, die Testausführung und die Erstellung des Build-Artefakts.

### Wichtige Maven-Befehle

| Befehl | Beschreibung |
|---|---|
| `mvn clean` | Entfernt bisherige Build-Ergebnisse. |
| `mvn compile` | Kompiliert den produktiven Java-Quellcode. |
| `mvn test` | Führt die konfigurierten automatisierten Tests aus. |
| `mvn clean test` | Bereinigt das Projekt und führt die Tests erneut aus. |
| `mvn package` | Erstellt das JAR-Artefakt. |
| `mvn verify` | Durchläuft den Maven-Lebenszyklus bis zur Verifikation. |
| `mvn -B clean verify` | Führt einen vollständigen Build im Batch-Modus aus. |

Vor dem Hochladen von Änderungen sollte folgender Befehl erfolgreich ausgeführt werden:

```bash
mvn -B clean verify
```

Bei erfolgreichem Build wird das Maven-Artefakt im Verzeichnis `target/` erstellt:

```text
target/evote-1.0-SNAPSHOT.jar
```

Die Erstellung des JAR-Artefakts bedeutet nicht automatisch, dass bereits eine vollständig ausführbare Endanwendung vorliegt.

### Automatisierte Tests

Für die Qualitätssicherung verwenden wir JUnit 5.

Die Tests dienen insbesondere zur Überprüfung von:

- Fachlichen Geschäftsregeln
- Verhalten der Domänenobjekte
- Gültigen und ungültigen Eingaben
- Zustandsänderungen
- Fehler- und Ausnahmefällen
- Fachlichen Berechnungen

Die Testdateien befinden sich unter `src/test/java`.

## Continuous Integration (CI)

Für das Projekt eVote wird GitHub Actions zur automatisierten Qualitätssicherung eingesetzt. Die Pipeline ist in .github/workflows/maven-ci.yml definiert.

Auslösung: Der Workflow startet bei Pushes in das Repository sowie bei Pull Requests mit dem Zielbranch main.

Build- und Testprozess: GitHub Actions richtet eine Ubuntu-Umgebung mit Java 25 (Temurin) ein. Anschließend wird das Projekt über mvn -B clean verify kompiliert, getestet und paketiert. Maven verwendet dafür insbesondere JUnit 5 und das Maven Surefire Plugin.

Automatisierte Tests: Die vorhandenen Domain-Tests prüfen unter anderem Abstimmungen, Abstimmungsoptionen, Abstimmungszeiträume, Stimmzettel und die Ergebnisberechnung. Beim lokalen Build am 08.12.2026 wurden 41 Tests erfolgreich ausgeführt.

Zusammenarbeit: Änderungen werden in Entwicklungsbranches vorgenommen und über Pull Requests nach main integriert. Der Statuscheck build-and-test soll vor dem Merge erfolgreich sein. Zusätzlich sind Code-Reviews vorgesehen.

Deployment: Ein automatisches Deployment ist bislang nicht implementiert. Die spätere Bereitstellung der Anwendung wird als separater CD-Prozess geplant.

### Ablauf des Workflows

1. Bereitstellung einer Ubuntu-Ausführungsumgebung.
2. Auschecken des GitHub-Repositorys.
3. Einrichtung von Java 25 mit Eclipse Temurin.
4. Bereitstellung des Maven-Caches.
5. Ausführung von `mvn -B clean verify`.
6. Bereitstellung des Build- und Testergebnisses.

Ein fehlgeschlagener Build oder Test muss vor der Integration der betreffenden Änderungen behoben werden.

Die Workflow-Ausführungen können im [Actions-Bereich des Repositorys](https://github.com/leonelkonla/eVote/actions) eingesehen werden.

## Entwicklung und Zusammenarbeit

### Branch-Strategie

Die Entwicklung erfolgt in separaten Git-Branches. Der `main`-Branch dient als zentraler, stabiler und integrierter Projektstand.

| Branch | Verwendung |
|---|---|
| `main` | Stabiler Projektstand und Grundlage für die Abgabe |
| Persönliche Entwicklungsbranches | Entwicklung durch einzelne Teammitglieder |
| `feature/*` | Optionale Branches für einzelne Funktionalitäten |
| `fix/*` | Optionale Branches für Fehlerkorrekturen |
| `docs/*` | Optionale Branches für Dokumentationsarbeiten |

### Empfohlener Entwicklungsworkflow

**1. In den eigenen Entwicklungsbranch wechseln**

```bash
git switch <eigener-branch>
```

**2. Aktuellen Stand von GitHub abrufen**

```bash
git fetch origin
```

**3. Änderungen aus main integrieren**

```bash
git merge origin/main
```

**4. Eigene Aufgabe bearbeiten**

Änderungen werden ausschließlich im vorgesehenen Entwicklungsbranch vorgenommen.

**5. Änderungen und Tests überprüfen**

```bash
git status
git diff
mvn -B clean verify
```

**6. Änderungen für den Commit auswählen**

```bash
git add <dateipfad>
git diff --cached
```

**7. Änderungen committen**

```bash
git commit -m "feat: describe implemented functionality"
```

**8. Entwicklungsbranch hochladen**

```bash
git push origin <eigener-branch>
```

**9. Pull Request erstellen**

Auf GitHub wird ein Pull Request vom Entwicklungsbranch in den `main`-Branch erstellt.

**10. Review und Integration**

Die Änderungen werden durch Teammitglieder überprüft. Nach erfolgreicher Qualitätssicherung und Freigabe können sie in `main` integriert werden.

### Geplante Schutzregeln für main

Zum Schutz des stabilen Projektstands sind folgende Regeln vorgesehen:

- Keine direkten Pushes auf `main`.
- Änderungen ausschließlich über Pull Requests integrieren.
- Mindestens eine Freigabe durch ein anderes Teammitglied.
- Erfolgreiche Maven-CI-Prüfung vor dem Merge.
- Aktualisierung des Entwicklungsbranches bei Bedarf.
- Auflösung offener Review-Kommentare.
- Keine Force Pushes auf `main`.
- Kein Löschen des `main`-Branches.

Die technische Durchsetzung dieser Regeln erfolgt nach Einrichtung der entsprechenden GitHub-Branch-Schutzregeln.

### Commit-Konventionen

Für nachvollziehbare Änderungen orientieren wir uns an Conventional Commits.

| Präfix | Bedeutung |
|---|---|
| `feat:` | Neue Funktionalität |
| `fix:` | Fehlerkorrektur |
| `refactor:` | Verbesserung der Codestruktur |
| `test:` | Ergänzung oder Anpassung von Tests |
| `docs:` | Änderungen an der Dokumentation |
| `chore:` | Allgemeine Projektorganisation |
| `ci:` | Änderungen an der Continuous Integration |
| `build:` | Änderungen an der Build-Konfiguration |

Beispiele:

```text
feat: implement voting mechanism
fix: prevent duplicate participation
test: add tests for voting period
docs: update architecture documentation
refactor: reorganize domain packages
chore: clean repository configuration
ci: configure Maven workflow
```

### Grundregeln für die Teamarbeit

- Vor Beginn einer Aufgabe den aktuellen Stand von `main` integrieren.
- Änderungen an gemeinsamen Klassen vorher im Team abstimmen.
- Kleine und nachvollziehbare Commits erstellen.
- Nur Dateien committen, die zur jeweiligen Aufgabe gehören.
- Keine lokalen IDE-Dateien oder Build-Ergebnisse hochladen.
- Vor einem Pull Request die automatisierten Tests ausführen.
- Merge-Konflikte sorgfältig und nachvollziehbar lösen.
- Änderungen anderer Teammitglieder nicht unbeabsichtigt überschreiben.
- Relevante Architekturentscheidungen dokumentieren.

## Git-Grundlagen

### Was ist Git?

Git ist ein dezentrales Versionskontrollsystem, das Entwicklungszustände von Dateien über den Projektverlauf hinweg speichert.

Es wurde ursprünglich von Linus Torvalds entwickelt und gehört heute zu den grundlegenden Werkzeugen der modernen Softwareentwicklung.

Jedes Teammitglied besitzt eine lokale Kopie des Repositorys einschließlich seiner Entwicklungshistorie. Ein gemeinsames Remote-Repository ermöglicht den Austausch und die Integration der Entwicklungsstände.

GitHub, GitLab und Bitbucket sind bekannte Plattformen zur Verwaltung von Git-Repositorys.

### Warum verwenden wir Git?

Git unterstützt die Organisation komplexer Entwicklungsprozesse und ermöglicht mehreren Personen, parallel am selben Projekt zu arbeiten.

Änderungen können nachvollzogen, verglichen und bei Bedarf rückgängig gemacht werden.

Durch separate Entwicklungsbranches können neue Funktionalitäten entwickelt und getestet werden, ohne den stabilen Hauptbranch unmittelbar zu verändern.

### Wichtige Git-Befehle

| Befehl | Beschreibung |
|---|---|
| `git init` | Erstellt ein neues lokales Repository. |
| `git clone` | Erstellt eine lokale Kopie eines Repositorys. |
| `git help` | Zeigt die Git-Hilfe an. |
| `git status` | Zeigt den aktuellen Arbeitszustand. |
| `git diff` | Zeigt noch nicht vorgemerkte Änderungen. |
| `git diff --cached` | Zeigt vorgemerkte Änderungen. |
| `git add` | Fügt Änderungen zur Staging Area hinzu. |
| `git commit` | Speichert vorgemerkte Änderungen als Commit. |
| `git fetch` | Ruft Änderungen aus dem Remote-Repository ab. |
| `git pull` | Ruft Remote-Änderungen ab und integriert sie. |
| `git push` | Überträgt lokale Commits zum Remote-Repository. |
| `git rm` | Entfernt versionierte Dateien. |
| `git mv` | Verschiebt oder benennt Dateien um. |
| `git log` | Zeigt die Commit-Historie. |
| `git branch` | Verwaltet Entwicklungsbranches. |
| `git switch` | Wechselt zwischen Branches. |
| `git merge` | Integriert Änderungen eines anderen Branches. |
| `git ls-files` | Zeigt die von Git versionierten Dateien. |
| `git check-ignore -v` | Überprüft, durch welche Regel eine Datei ignoriert wird. |

### Branches und Merge-Konflikte

Branches ermöglichen die Trennung verschiedener Aufgaben, Entwicklungskontexte und Arbeitsstände.

Merge-Konflikte können entstehen, wenn Änderungen aus verschiedenen Branches nicht automatisch zusammengeführt werden können, beispielsweise bei unterschiedlichen Änderungen an derselben Stelle einer Datei.

Moderne Entwicklungsumgebungen wie Eclipse oder Anwendungen wie GitHub Desktop unterstützen die Identifikation und Auflösung solcher Konflikte.

Nach der Auflösung eines Merge-Konflikts muss der integrierte Projektstand erneut überprüft und getestet werden.

### Lokales Repository und Remote-Repository

| Bereich | Beschreibung |
|---|---|
| Working Directory | Lokales Arbeitsverzeichnis mit den aktuellen Dateien und Änderungen. |
| Staging Area | Bereich für Änderungen, die für den nächsten Commit ausgewählt wurden. |
| Local Repository | Lokale Versionshistorie mit den gespeicherten Commits. |
| Remote Repository | Gemeinsames Repository auf GitHub zum Austausch der Entwicklungsstände. |

Der grundlegende Git-Workflow:

```text
Working Directory
        │
        │ git add
        ▼
   Staging Area
        │
        │ git commit
        ▼
 Local Repository
        │
        │ git push
        ▼
 Remote Repository
      (GitHub)
```

### GitHub als Austauschplattform

GitHub dient als zentrale Plattform für die Zusammenarbeit und Verwaltung des Projekts.

Neben der Speicherung und dem Austausch der versionierten Projektdateien unterstützt GitHub:

- Pull Requests
- Code Reviews
- Issues und Aufgabenverwaltung
- Branch-Schutzregeln
- Automatisierte Workflows
- Nachvollziehbare Entwicklungshistorie

## Dokumentation

Die Projektdokumentation befindet sich zentral im Verzeichnis [`docs/`](docs/).

### Architektur- und UML-Diagramme

| Dokument | Verweis |
|---|---|
| Bounded Contexts | [Diagramm anzeigen](docs/Diagramme/Bounded%20Contexts.png) |
| Event Storming | [Diagramm anzeigen](docs/Diagramme/Event%20Storming.png) |
| Hexagonale Architektur | [Diagramm anzeigen](docs/Diagramme/Hexagonale%20Architektur.png) |
| Modularer Monolith | [Diagramm anzeigen](docs/Diagramme/Monolith.png) |
| Systemarchitektur | [Diagramm anzeigen](docs/Diagramme/Systemarchitektur.png) |
| UML-Klassendiagramm | [PDF anzeigen](docs/Diagramme/UML%20Diagramm_eVote.pdf) |

### Übungsblätter

| Übungsblatt | Dokumentation |
|---|---|
| Übungsblatt 03 | [Dokumentation anzeigen](docs/%C3%9Cbungsbl%C3%A4tter/%C3%9Cbungsblatt_03.md) |
| Übungsblatt 02 | [Dokumentation anzeigen](docs/%C3%9Cbungsbl%C3%A4tter/%C3%9Cbungsblatt_02.md) |

Die Dokumentation wird während der Entwicklung kontinuierlich ergänzt und aktualisiert.

## Projektstatus

**Das Projekt befindet sich in aktiver Entwicklung.**

Aktuell liegt der Schwerpunkt auf der fachlichen Domänenmodellierung, der Projektarchitektur und dem Aufbau einer einheitlichen Entwicklungsumgebung.

### Technischer Zwischenstand

Stand: 05.12.2026

- Einheitliches Maven-Projekt eingerichtet.
- Zentrale Package-Struktur definiert.
- Domänenklassen implementiert.
- Automatisierte Domänentests vorhanden.
- Repository-Struktur bereinigt.
- Zentrale Gitignore-Konfiguration eingerichtet.
- Maven-CI-Workflow konfiguriert.
- Lokaler Maven-Build erfolgreich.

### Letztes dokumentiertes lokales Build-Ergebnis

| Kennzahl | Ergebnis |
|---|---|
| Java-Version | 25 |
| Kompilierte produktive Java-Dateien | 13 |
| Kompilierte Java-Testdateien | 8 |
| Ausgeführte Tests | 42 |
| Fehlgeschlagene Tests | 0 |
| Testfehler | 0 |
| Übersprungene Tests | 0 |
| Maven-Build | BUILD SUCCESS |

Die Zahlen stellen eine Momentaufnahme des Entwicklungsbranches dar und werden durch die weitere Entwicklung verändert.

### Weitere Entwicklung

- Ausbau der fachlichen Domäne.
- Implementierung der Application-Schicht.
- Implementierung technischer Adapter.
- Entwicklung der Benutzerschnittstelle.
- Erweiterung der automatisierten Tests.
- Weiterentwicklung der Projektdokumentation.
- Technische Absicherung des stabilen Main-Branches.

## Beitrag im Team

Die Entwicklung von eVote erfolgt gemeinschaftlich im Rahmen des Semesterprojekts.

### Bisher dokumentierte Beiträge zur Projektdokumentation

- **Leonel:** Initialisierung des Projekts sowie die Abschnitte Projektbeschreibung, funktionale Anforderungen, Technologien und Entwicklung.
- **Jannis:** Git-Grundlagen, Vorteile der Versionsverwaltung, Git-Befehle, Branches und Merge-Konflikte, lokale und entfernte Repositorys sowie GitHub als Austauschplattform.

Weitere Beiträge und Entwicklungsaktivitäten können über die Commit-Historie und die Pull Requests des GitHub-Repositorys nachvollzogen werden.

---

**eVote – Semesterprojekt im Modul Moderne Softwareentwicklung**

Diese Dokumentation wird im Verlauf der Projektentwicklung kontinuierlich aktualisiert.