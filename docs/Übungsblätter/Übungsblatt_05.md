# eVote – Übung 5

## Überblick und Anwendung einfacher Softwaremetriken

**Projekt:** eVote  
**Stand der Analyse:** 27.12.2026  
**Technologie:** Java 25, Maven, Eclipse  
**Analyseinstrumente:** PMD 7.17.0 über Maven, CPD 7.17.0 über Maven, SonarQube for IDE (ergänzende Sichtung), manuelle Codeinspektion und LLM-gestützte Bewertung.

## Aufgabe 1

### 1. Ziel und Vorgehen

Ziel war es, anhand einfacher Softwaremetriken potenziell komplexe oder stark gekoppelte Bereiche des Java-Backends zu erkennen und mithilfe eines LLM angemessene Verbesserungen abzuleiten. Stellvertretend wurden zwei fachlich wichtige Application Services näher betrachtet: `ErgebnisService` (Ergebnisberechnung/-veröffentlichung) und `StimmabgabeApplicationService` (Stimmabgabe). Ergänzend wurden der produktive Java-Code mit PMD und Duplikate mit CPD untersucht.

Der Maven-Lauf wurde in Eclipse mit folgenden Goals gestartet:

```text
clean compile pmd:pmd pmd:cpd
```

Das Maven PMD Plugin `3.28.0` verwendete PMD `7.17.0`. Der Build kompilierte **38 Java-Quelldateien** mit Java 25 und endete mit **`BUILD SUCCESS`**. PMD und CPD erzeugten die Berichte `target/reports/pmd.html` und `target/reports/cpd.html`.

### 2. Gemessene Softwaremetriken

Die numerischen Methodenmetriken wurden durch manuelle Codeinspektion erhoben und gegen die dokumentierte Codebasis aus Übung 4 abgeglichen. Der Maven-PMD-Bericht selbst gibt diese Zahlen **nicht** als vollständige Statistik pro Methode aus.

| Metrik | `ErgebnisService` | `StimmabgabeApplicationService` |
|---|---:|---:|
| Öffentliche Methoden (ohne Konstruktor) | 3 | 1 |
| Private Methoden (ohne Konstruktor) | 1 | 0 |
| **Methoden insgesamt (ohne Konstruktor)** | **4** | **1** |
| Maximale Anzahl an Methodenparametern | 2 | 3 |
| Parameter des Konstruktors | 8 | 6 |
| Direkt injizierte Abhängigkeiten | 8 | 6 |

**Parameter pro Methode:**

| Klasse | Methode | Parameterzahl |
|---|---|---:|
| `ErgebnisService` | Konstruktor `ErgebnisService(...)` | 8 |
| `ErgebnisService` | `berechneErgebnis(adminId, abstimmungId)` | 2 |
| `ErgebnisService` | `veroeffentlicheErgebnis(adminId, abstimmungId)` | 2 |
| `ErgebnisService` | `ladeErgebnis(abstimmungId)` | 1 |
| `ErgebnisService` | `pruefeEigentuemerUndAbschluss(adminId, abstimmungId)` | 2 |
| `StimmabgabeApplicationService` | Konstruktor `StimmabgabeApplicationService(...)` | 6 |
| `StimmabgabeApplicationService` | `stimmeAbgeben(authentifizierteBuergerId, abstimmungId, optionId)` | 3 |

**Vertiefung: `stimmeAbgeben()`**

- Zwei `if`-Anweisungen; kein `&&`, ein `||`.
- Manuell ermittelte zyklomatische Komplexität nach der hier verwendeten Zählweise: **1 + 2 (`if`) + 1 (`||`) = 4**.
- Methodenlänge in der betrachteten Codefassung: **23 physische Zeilen**, einschließlich der öffnenden und schließenden Methodenklammer; andere LOC-Konventionen können einen anderen Wert liefern.

### 3. Ergebnisse der Werkzeuganalyse

| Werkzeug / Prüfung | Ergebnis | Aussagegrenze |
|---|---|---|
| Maven-Compiler | 38 Quelldateien erfolgreich kompiliert | Bestätigt Kompilierbarkeit, keine umfassende Qualitätsbewertung. |
| PMD 7.17.0 | **0 gemeldete Regelverstöße** („PMD found no problems in your source code.“) | Bezieht sich auf das **aktivierte Standard-Regelwerk**, nicht auf alle denkbaren Probleme. |
| CPD 7.17.0 | **0 erkannte Duplikate** („CPD found no problems in your source code.“) | Die standardmäßige Erkennungsschwelle beträgt **100 Tokens**; kleinere Wiederholungen sind nicht ausgeschlossen. |
| SonarQube for IDE | Report zeigte **0 Einträge** | Der vollständige Umfang der IDE-Analyse konnte nicht abschließend verifiziert werden; daher kein eigenständiger Nachweis für Fehlerfreiheit. |

### 4. Interpretation der Metriken

Die untersuchte Methode `stimmeAbgeben()` besitzt mit einer manuell ermittelten Komplexität von 4 eine überschaubare direkte Verzweigungsstruktur. Ihre 23 Zeilen sind kein unmittelbarer Hinweis auf eine überlange Methode. Wichtig ist, dass Geschäftsregeln bereits an passende Domänenobjekte und Repositories delegiert werden, etwa mit `abstimmung.pruefeStimmabgabe(...)` und `stimmen.speichereAtomar(...)`. Die atomare Speicherung schützt die Konsistenz gegen doppelte Stimmabgabe; sie darf durch eine bloße Aufteilung der Methode nicht geschwächt werden.

Auffälliger sind die **sechs bzw. acht Konstruktorparameter**. Sie zeigen, dass die beiden Application Services mehrere unmittelbare Kollaborationspartner koordinieren. Das ist bei Use-Case-orientierten Services nicht grundsätzlich fehlerhaft, kann aber auf erhöhte Kopplung, aufwendiges Test-Setup und erschwerte Wartung hindeuten. Beim `ErgebnisService` liegen beispielsweise Ergebnisberechnung, Veröffentlichung und Abfrage in einer Klasse. Diese Verantwortlichkeiten könnten bei zukünftigem Wachstum getrennt werden.

### 5. LLM-gestützte Optimierungsvorschläge und Entscheidung

**Vorschlag A – `ErgebnisService` bei wachsender Komplexität in Use Cases aufteilen:** `ErgebnisBerechnungService`, `ErgebnisVeroeffentlichungService` und gegebenenfalls `ErgebnisAbfrageService` könnten jeweils nur die benötigten Abhängigkeiten erhalten. **Bewertung:** Plausible spätere Refactoring-Option, aktuell aber keine zwingende Maßnahme. Vorher müssten Transaktionsgrenzen, fachliche Berechtigungsprüfungen und Ereignisveröffentlichung durch Tests abgesichert werden.

**Vorschlag B – Stimmabgabeprüfungen bei Bedarf extrahieren:** Die Prüfung der Bürgerberechtigung könnte in eine sprechend benannte Hilfsmethode ausgelagert werden, falls weitere Regeln dazukommen. **Bewertung:** Bei derzeitiger Methodenlänge und Komplexität ist eine sofortige Aufteilung nicht notwendig. Die jetzige Reihenfolge aus Berechtigungsprüfung, Abstimmungsprüfung und atomarer Speicherung bleibt gut nachvollziehbar.

**Vorschlag C – Nicht reflexartig Parameterobjekte erzeugen:** Es wäre möglich, acht Konstruktorparameter künstlich in einem einzigen Sammelobjekt zu verstecken. **Bewertung:** Das würde die sichtbare Parameteranzahl senken, ohne die tatsächliche Kopplung zu reduzieren, und wird deshalb **nicht** empfohlen.

**Entscheidung:** Kein unbegründetes Refactoring allein aufgrund einer Kennzahl. Die bestehenden fachlichen Invarianten und die Testbarkeit haben Vorrang. Die auffälligen Abhängigkeiten werden als Beobachtung dokumentiert und bei weiteren Funktionsänderungen erneut geprüft.

### 6. Fazit

Die grundlegenden Codequalitätsprüfungen konnten erfolgreich über Maven ausgeführt werden. PMD meldete mit dem verwendeten Regelwerk keine Verstöße und CPD keine Duplikate oberhalb seiner Erkennungsschwelle. Die manuell erhobenen Kennzahlen deckten dennoch einen potenziell relevanten Bereich auf: die relativ hohe Zahl direkter Abhängigkeiten in den Application Services. Das LLM half bei der Interpretation und beim Abwägen konkreter Refactoring-Alternativen. Für den aktuellen Projektstand ist die **bewusste Beibehaltung der bestehenden Implementierung** vertretbar; bei zunehmendem Funktionsumfang sollte besonders der `ErgebnisService` erneut betrachtet werden.

**Erfüllte Bestandteile von Aufgabe 1:** Erfassung grundlegender Methoden- und Parametermetriken; Nutzung eines Analysewerkzeugs (PMD/CPD über Maven); Identifikation und Bewertung potenziell komplexer Bereiche; dokumentierte LLM-Optimierungsvorschläge mit begründeter Entscheidung.

---

**Nachweise im lokalen Projekt:** `pom.xml`, `target/reports/pmd.html`, `target/reports/cpd.html`, `target/pmd.xml`, `target/cpd.xml`. Die Dateien unter `target/` sind generierte Berichte und werden typischerweise nicht in Git versioniert; die Messwerte und Interpretationen bleiben durch dieses Dokument nachvollziehbar.

**Referenz:** Übungsblatt 5, Aufgabe 1, „Überblick und Anwendung einfacher Metriken“.  
**Tooldokumentation:** [Apache Maven PMD Plugin 3.28.0](https://maven.apache.org/plugins-archives/maven-pmd-plugin-3.28.0/usage.html), [CPD-Grenzwert](https://maven.apache.org/plugins-archives/maven-pmd-plugin-3.28.0/cpd-mojo.html).

## Aufgabe 2: Test Coverage erweitern und Code Coverage verbessern

### 1. Technische Umsetzung


Die Testabdeckung wird reproduzierbar über Maven gemessen, **ohne ein zusätzliches Eclipse-Plugin** zu installieren.

**Bereits vorhandene Projektkonfiguration:** Java 25, JUnit 5.14.4, Maven Compiler Plugin 3.14.1 und Maven Surefire Plugin 3.5.6.

**Ergänzung in `pom.xml` innerhalb von `<build><plugins>`:**

```xml
<!-- Testabdeckung mit JaCoCo -->
<plugin>
    <groupId>org.jacoco</groupId>
    <artifactId>jacoco-maven-plugin</artifactId>
    <version>0.8.16</version>
    <executions>
        <execution>
            <id>prepare-agent</id>
            <goals>
                <goal>prepare-agent</goal>
            </goals>
        </execution>
        <execution>
            <id>report</id>
            <phase>verify</phase>
            <goals>
                <goal>report</goal>
            </goals>
        </execution>
    </executions>
</plugin>
```

Nach dem Aktualisieren des Maven-Projekts in Eclipse wurde der Build über **Run As → Maven build…** mit folgendem Ziel gestartet:

```bash
clean verify
```

Der JaCoCo-HTML-Bericht wurde unter `target/site/jacoco/index.html` erzeugt und im Browser geöffnet. `prepare-agent` erfasst die Ausführung während der JUnit-Tests; in der Phase `verify` erstellt JaCoCo den Coverage-Bericht.

### 2. Gemessene Gesamtwerte

Die folgenden Angaben stammen aus dem tatsächlich erzeugten JaCoCo-Bericht vom **27.12.2026** (siehe Nachweis in Abschnitt 7).

| Kennzahl | Messwert | Einordnung |
|---|---:|---|
| Instruction Coverage (Anweisungen) | **83 %** | 1.705 von 2.042 Anweisungen abgedeckt; 337 verfehlt |
| Branch Coverage (Verzweigungen) | **72 %** | 104 von 144 Zweigen abgedeckt; 40 verfehlt |
| Line Coverage (Codezeilen) | **ca. 86 %** | 326 von 380 Zeilen abgedeckt; 54 verfehlt |
| Method Coverage | **ca. 88 %** | 109 von 124 Methoden abgedeckt; 15 verfehlt |
| Class Coverage | **ca. 97 %** | 29 von 30 Klassen abgedeckt; 1 verfehlt |

**Bewertung:** Der beispielhafte Zielwert von 80 % wird bei der **Anweisungsabdeckung (83 %)** und der **Zeilenabdeckung (ca. 86 %)** bereits erreicht. Die **Zweigabdeckung (72 %)** zeigt jedoch, dass nicht alle Entscheidungsfälle ausreichend getestet sind.

### 3. Abdeckung nach Paketen

| Paket | Instruction Coverage | Branch Coverage |
|---|---:|---:|
| `de.evote` | 0 % | n/a |
| `de.evote.infrastructure` | 83 % | 50 % |
| `de.evote.application` | 91 % | 83 % |
| `de.evote.domain.abstimmungsverwaltung` | 93 % | 86 % |
| `de.evote.domain.ergebnisauswertung` | 95 % | 71 % |
| `de.evote.domain.gemeinsam` | 66 % | 50 % |
| `de.evote.domain.nutzerverwaltung` | 100 % | 70 % |
| `de.evote.domain.ereignisse` | 100 % | n/a |
| `de.evote.domain.stimmabgabe` | 100 % | n/a |

**Auffälligkeiten:**

- Die zentrale Anwendungsschicht (`application`) sowie die Abstimmungsverwaltung sind bereits gut abgedeckt.
- In `infrastructure` sind lediglich **50 % der Zweige** abgedeckt. Dort sollten insbesondere Fehler- und Ausnahmewege geprüft werden.
- Für `domain.ergebnisauswertung` (**71 %**) und `domain.nutzerverwaltung` (**70 %**) besteht bei den Entscheidungsfällen ebenfalls Verbesserungspotenzial.
- Das Paket `de.evote` weist eine nicht abgedeckte Klasse auf. Zunächst ist zu klären, ob es sich lediglich um einen Anwendungseinstiegspunkt handelt, bevor dafür ein zusätzlicher Test geschrieben wird.
- **n/a** bedeutet, dass für den jeweiligen Bereich keine auswertbaren Zweige vorhanden sind; es bedeutet nicht 0 %.

### 4. LLM-Unterstützung: Ideen für gezielte zusätzliche Tests

Auf Basis der Architektur von eVote und der Coverage-Lücken wurden mit einem LLM folgende **Testvorschläge** abgeleitet. Sie sind als Prüf- und Implementierungsplan zu verstehen; ihre Durchführung ist **noch nicht durch den vorliegenden Bericht belegt**.

| Priorität | Bereich | Vorgeschlagener Testfall | Erwartetes Verhalten |
|---|---|---|---|
| Hoch | Stimmabgabe | Dieselbe Person gibt für dieselbe Abstimmung ein zweites Mal eine Stimme ab. | Erneute Stimmabgabe wird abgelehnt; kein zweiter Stimmzettel gespeichert. |
| Hoch | Abstimmungszeitraum | Abstimmung direkt vor Beginn, exakt zum Beginn und exakt zum Ende (`[beginn, ende)`). | Vor Beginn abgelehnt, zum Beginn erlaubt, zum Ende abgelehnt. |
| Hoch | Berechtigung | Nicht berechtigte oder unbekannte Person versucht abzustimmen. | Stimmabgabe wird abgelehnt. |
| Hoch | Stimmabgabe | Ungültige bzw. nicht zur Abstimmung gehörende Option. | Ungültige Option wird abgelehnt. |
| Hoch | Ergebnisauswertung | Ergebnis wird vor dem vorgesehenen Veröffentlichungszeitpunkt angefordert oder veröffentlicht. | Geschäftsregel zur Ergebnisfreigabe wird eingehalten. |
| Mittel | Infrastruktur | Repository bekommt fehlende IDs, Konflikte oder doppelte Einträge. | Definierte Fehlerfälle und Konsistenzregeln greifen. |

**Vorgehen für eine echte Coverage-Verbesserung:** Im JaCoCo-Bericht das jeweilige Paket öffnen, dann die betroffene Klasse auswählen. Rot bzw. gelb markierte Zweige mit den vorhandenen JUnit-Tests vergleichen. Nur fehlende, fachlich relevante Fälle als Tests ergänzen und anschließend `clean verify` wiederholen.

### 5. Fachliche Bewertung und Zwischenfazit

Die ermittelte Testabdeckung ist für den aktuellen Entwicklungsstand solide. Insbesondere die Kernlogik zur Verwaltung von Abstimmungen und die Anwendungsschicht sind vergleichsweise umfangreich abgedeckt. Die Zahl der ausgeführten Zeilen allein ist jedoch kein ausreichender Qualitätsnachweis: Ein Test kann Code ausführen, ohne das korrekte Verhalten mit aussagekräftigen Assertions zu überprüfen.

Für eVote sind daher negative Szenarien und Randbedingungen besonders wichtig. Die größte unmittelbar sichtbare Verbesserungschance liegt in der **Branch Coverage** der Infrastruktur und bei fachlichen Entscheidungsregeln. Der LLM-Einsatz war hilfreich, um daraus priorisierte, fachlich motivierte Testideen abzuleiten; jeder Vorschlag muss vor der Implementierung gegen die tatsächlichen Geschäftsregeln und vorhandenen Tests geprüft werden.

**Nachweisbarer Stand:** Die JaCoCo-Integration und die Coverage-Messung sind erfolgreich umgesetzt. Das 80-%-Beispielziel wird bei Instruction Coverage und Line Coverage bereits erreicht. **Eine Erhöhung der Testabdeckung durch neu implementierte Tests ist anhand der bislang vorliegenden Belege noch nicht dokumentiert.** Um die Aufgabenstellung vollständig im Sinne von „Test Coverage erweitern“ nachzuweisen, sind zusätzliche Tests sowie ein erneuter JaCoCo-Bericht mit Vorher-Nachher-Vergleich erforderlich.

### 6. Beweismittel

**Abbildung 1 – JaCoCo-Gesamtbericht des Projekts eVote vom 27.12.2026:** im Ordner `docs/Img`. Die erzeugten Dateien unter `target/` werden nicht in Git versioniert.
**Reproduzierbarkeit:** `mvn clean verify` bzw. in Eclipse Maven Build mit Goal `clean verify`; Bericht: `target/site/jacoco/index.html`.

## Aufgabe 3: Technical Debt und Regelverletzungen

### 2. Werkzeuge und tatsächlich gemessene Ergebnisse

| Werkzeug/Methode | Ausführung bzw. Ergebnis | Beleg |
|---|---|---|
| Maven PMD Plugin 3.28.0 / PMD 7.17.0 | Analyse ausgeführt; **0 gemeldete Regelverstöße** im aktivierten Regelwerk | `target/reports/pmd.html`, `target/pmd.xml` |
| PMD CPD 7.17.0 | **0 gefundene Code-Duplikate** oberhalb der konfigurierten Erkennungsschwelle (Standard: 100 Tokens) | `target/reports/cpd.html`, `target/cpd.xml` |
| JaCoCo 0.8.16 | **83 % Instruction Coverage**, **72 % Branch Coverage**, ca. **86 % Line Coverage** | `target/site/jacoco/index.html`, Bericht aus Aufgabe 2 |
| Manuelle Analyse (Aufgabe 1) | `ErgebnisService`: **8** Konstruktorparameter; `StimmabgabeApplicationService`: **6** | Messprotokoll aus Aufgabe 1 |
| SonarQube for IDE | Report zeigte keine Einträge; der vollständige Analyseumfang wurde nicht unabhängig verifiziert | Beobachtung in Eclipse |
| Maven Versions Plugin | Versionsprüfung ausgeführt; Konsolenlauf endete mit **`BUILD SUCCESS`** | Maven-Konsolenausgabe vom **27.12.2026, 18:18:06 +01:00** |

Die Ergebnisse belegen keine großen Duplikate oder Verstöße gegen die aktuell aktivierten PMD-Regeln. Sie beweisen **nicht**, dass eVote technisch schuldenfrei ist.

### 3. Auswertung des Maven-Versionschecks

Ausgeführte Maven-Ziele:

```text
versions:display-dependency-updates versions:display-plugin-updates
```

Die übermittelte Konsolenausgabe endet mit:

```text
[INFO] All plugins with a version specified are using the latest versions.
[INFO] All plugins have a version specified.
[WARNING] Project does not define minimum Maven version required for build
[INFO] Plugins require minimum Maven version of: 3.6.3
[ERROR] Project does not define required minimum version of Maven.
[INFO] BUILD SUCCESS
```

#### 3.1 Was die Meldungen bedeuten

1. **Der Prüf-Befehl war erfolgreich.** Das abschließende `BUILD SUCCESS` bestätigt den erfolgreichen Abschluss dieses Maven-Laufs. Die eingeblendeten `[ERROR]`-Zeilen stammen aus der Diagnose des Versionsplugins und sind **kein fehlgeschlagener Maven-Build**.
2. **Fehlende Maven-Mindestversion:** Die `pom.xml` erzwingt bisher keine Mindestversion für Maven. Das ist ein kleiner, bestätigter Reproduzierbarkeits-/Build-Konfigurationsbefund. Das Versionsplugin nennt **Maven 3.6.3** als Mindestanforderung der verwendeten Plugins.
3. **Versionen mit Maven-Voraussetzungen:** Die Konsolenausgabe enthält zusätzlich eine nach erforderlicher Maven-Version gruppierte Liste möglicher Plugin-Versionen. Ihre Einträge sind **nicht** als pauschale Upgrade-Anweisung zu verstehen. Insbesondere Einträge wie `3.14.1 -> 2.0.2` beschreiben ältere Kompatibilitätsstufen und sind **keine sinnvollen Downgrade-Empfehlungen**.
4. **Direkte Bibliotheks-Abhängigkeiten:** Der bereitgestellte Logauszug beginnt mitten in Downloadmeldungen und enthält **keine sichtbare zusammenfassende Ergebniszeile** des Ziels `display-dependency-updates`. Ob `junit-jupiter:5.14.4` zum Prüfzeitpunkt als veraltet ausgewiesen wurde, kann daher aus diesem Beleg **nicht sicher festgestellt werden**.

#### 3.2 Sichtbare Versionskandidaten bei Maven-Plugins

| Komponente | In der `pom.xml` | Im Log genannter Kandidat bzw. Status | Einordnung |
|---|---:|---|---|
| Maven Compiler Plugin | 3.14.1 | 3.16.0 unter „Require Maven 3.6.3“ | Möglicher Update-Kandidat; erst nach Prüfung der tatsächlichen Maven-Umgebung und Java-25-Builds ändern |
| Maven Surefire Plugin | 3.5.6 | 3.6.1 unter Maven 3.6.3; 3.7.0 unter Maven 3.9.0 | Update-Kandidat abhängig von der Maven-Version; JUnit-Tests anschließend vollständig ausführen |
| Maven PMD Plugin | 3.28.0 | 3.28.0 in der Maven-3.6.3-Gruppe | Kein neuerer Kandidat aus dem sichtbaren Log belegt |
| JaCoCo Maven Plugin | 0.8.16 | 0.8.16 in der Maven-3.0-Gruppe | Kein neuerer Kandidat aus dem sichtbaren Log belegt |
| JUnit Jupiter (Testbibliothek) | 5.14.4 | **Aus bereitgestelltem Logauszug nicht bestimmbar** | Kein Update ohne gesicherten Versionsbefund |

Das Versionsplugin meldet außerdem wörtlich, dass alle explizit versionierten Plugins die „latest versions“ verwenden. Wegen der zusätzlichen, nach Maven-Voraussetzung gegliederten Kandidatenliste ist der Befund **nicht als uneingeschränkte Aussage „alle Komponenten aktuell“** zu dokumentieren. Neue Versionen sind keine nachgewiesenen Sicherheitsprobleme.

### 4. Technische Schulden und Schweregrad

| Bereich | Tatsächlicher Befund | Schweregrad | Begründung |
|---|---|---|---|
| PMD-Regelverstöße | 0 gemeldete Verstöße | **Keiner bestätigt** | Kein akuter Handlungsbedarf aus den aktivierten PMD-Regeln |
| Code-Duplizierung | 0 CPD-Funde ab Standardschwelle | **Keiner bestätigt** | Kleinere Wiederholungen unterhalb der Schwelle bleiben möglich |
| Maven-Mindestversion | Nicht in der POM erzwungen | **Niedrig** | Unterschiedliche lokale Maven-Versionen könnten später zu nicht reproduzierbaren Builds führen |
| Build-Plugin-Versionen | Im Log werden neuere Compiler-/Surefire-Versionen mit Maven-Voraussetzungen genannt | **Niedrig / Prüfbedarf** | Technischer Wartungsbedarf, aber kein Defekt oder Sicherheitsproblem nachgewiesen |
| Service-Kopplung | 8 bzw. 6 Konstruktorparameter | **Mittel / Prüfbedarf** | Kann Wartbarkeit beeinträchtigen; die Zahl allein beweist kein schlechtes Design |
| Infrastruktur-Testabdeckung | Nur 50 % Branch Coverage | **Mittel** | Nicht ausgeführte Fehler- und Randfallzweige erhöhen das Risiko unbemerkter Fehler |
| Gesamte Zweigabdeckung | 72 % Branch Coverage | **Niedrig bis mittel** | Gezielte Tests sind sinnvoller als pauschales Maximieren von Prozentwerten |
| JUnit-Versionsstand | Im geteilten Auszug nicht abschließend belegt | **Offen** | Keine belastbare Einstufung allein aufgrund eines unvollständigen Logs |

**Keine bestätigte kritische Regelverletzung oder Sicherheitslücke** wurde durch die ausgeführten Analysen nachgewiesen. Die Bewertungen „niedrig“ und „mittel“ sind LLM-gestützte Priorisierungsvorschläge.

### 5. LLM-Vorschläge zur Reduzierung technischer Schulden

Die folgenden Maßnahmen wurden anhand der gemessenen Befunde vorgeschlagen und anschließend auf Nutzen und Eingriffsrisiko bewertet:

| Priorität | Maßnahme | Erwarteter Nutzen | Entscheidung / Status |
|---|---|---|---|
| 1 – Mittel | In JaCoCo die **nicht abgedeckten Infrastrukturzweige** prüfen und gezielte Fehler-/Randfalltests ergänzen | Höhere Sicherheit bei Fehlerbehandlung und In-Memory-Repositories | **Empfohlen; noch nicht umgesetzt** |
| 2 – Mittel | Verantwortlichkeiten und Abhängigkeiten von `ErgebnisService` und `StimmabgabeApplicationService` überprüfen | Bessere Wartbarkeit, falls eine tatsächliche Überfrachtung vorliegt | **Prüfung empfohlen; kein vorschnelles Refactoring** |
| 3 – Niedrig | Mindestversion von Maven über das `maven-enforcer-plugin` festlegen, abgestimmt auf CI und Entwicklungsumgebung | Reproduzierbarere Builds | **Empfohlen; noch nicht umgesetzt** |
| 4 – Niedrig | Compiler-/Surefire-Updates einzeln in einem separaten Commit testen | Langfristige Wartbarkeit und Kompatibilität | **Optional; keine sofortige Änderung** |
| 5 – Niedrig | PMD, CPD und JaCoCo regelmäßig ausführen und Ergebnisse dokumentieren | Frühe Erkennung zukünftiger Qualitätsverschlechterung | **Analysewerkzeuge eingerichtet; regelmäßige Nutzung empfohlen** |

**Begründete Nicht-Änderung:** Es werden keine Methoden allein wegen einer hohen Parameteranzahl aufgeteilt, keine Versionen blind aktualisiert und keine künstlichen PMD-Regelverletzungen erzeugt. Zuerst wird der fachliche Nutzen einer Änderung geprüft.

### 6. Fazit zu dieser Teilaufgabe

Die automatisierte Qualitätsanalyse des eVote-Projekts ist erfolgreich durchgeführt. PMD meldet unter seinen aktiven Regeln **0 Verstöße**, CPD keine größeren Duplikate. Die JaCoCo-Analyse zeigt insgesamt gute Abdeckung, allerdings konkrete Lücken bei Infrastruktur-Verzweigungen. Die Versionsprüfung wurde ebenfalls mit `BUILD SUCCESS` beendet und weist auf eine **nicht deklarierte Maven-Mindestversion** hin. Für Compiler und Surefire sind versions- und Maven-abhängige Update-Kandidaten sichtbar; ein bestätigter JUnit-Versionsrückstand lässt sich aus dem vorliegenden Konsolenausschnitt nicht ableiten.

Die wichtigsten technischen Verbesserungspotenziale betreffen daher **gezielte Tests kritischer Zweige**, **die Überprüfung der Service-Kopplung** und **eine klar definierte Build-Umgebung**. Das LLM half bei der risikobasierten Einordnung, bei der Unterscheidung zwischen Messbefund und Verdacht sowie bei der Priorisierung konkreter Maßnahmen. **Die Maßnahmen sind dokumentiert, aber nicht als bereits umgesetzt ausgegeben.**

Damit liegt der von Übungsblatt 5, Aufgabe 3, verlangte **Output: Dokumentation der technischen Schuld und von Maßnahmen zur Reduzierung** vor.


## Aufgabe 4 - Frontend-Entwicklung und Erweiterung der Anwendung eVote

### 1. Aufbau

```text
Browser (HTML/CSS/JavaScript)
   │ HTTP (localhost)
   ▼
EVoteWebServer (Web-Adapter)
   ├── AbstimmungsUebersichtService (Read-Model / DTO)
   ├── NutzerService
   ├── AbstimmungService
   ├── StimmabgabeApplicationService
   └── ErgebnisService
          │
          ▼
     DDD-Fachmodell und Repository-Interfaces
          │
          ▼
     In-Memory-Repositories
```

Das Lese-DTO vermeidet, veränderliche Domänenobjekte an die UI weiterzugeben. Die Geschäftsregeln zur Berechtigung, zum Zeitraum und zur Mehrfachabstimmung bleiben im Java-Backend. Die öffentliche Ergebnis-API verwendet die bestehende Freigabeprüfung.

### 2. Implementierte UI-Funktionen

| Oberfläche | Funktion | Backend-Anbindung |
|---|---|---|
| Besucher | Abstimmungen, Status und Optionen ansehen | `GET /api/abstimmungen` |
| Bürger | Demo-Anmeldung | `POST /api/login` |
| Bürger | Abstimmen (nur einmal je Abstimmung) | `POST /api/stimmen` |
| Alle | Veröffentlichte Ergebnisse ansehen | `GET /api/ergebnisse?abstimmungId=…` |
| Administrator | Neue Abstimmung mit zwei Optionen erstellen und starten | `POST /api/admin/erstellen` |
| Administrator | Abstimmung schließen, berechnen und Ergebnis freigeben | `POST /api/admin/schliessen` |

Die UI enthält beschriftete Felder, responsive Abstimmungskarten, Status- und Fehlermeldungen sowie eine rollenabhängige Admin-Ansicht.

### 3. UI-Testkonzept und Prüfstatus

**Enthaltene automatisierte JUnit-Tests:**

1. Read-Model: Aktive Abstimmung innerhalb des Zeitraums ist abstimmbar.
2. Read-Model: Nach Ablauf der Frist ist eine noch „AKTIV“ gekennzeichnete Abstimmung nicht mehr abstimmbar.
3. Read-Model: Ein bereits angezeigter DTO-Eintrag verändert sich nicht mit dem Domänenaggregat.
4. HTTP-API: Ohne Anmeldung keine Stimme; mit Anmeldung genau eine Stimme möglich.
5. HTTP-API: Ergebnis vor Freigabe nicht abrufbar, nach Admin-Schließen/Freigabe abrufbar.
6. HTTP-API: Bürger darf keine Admin-Funktion ausführen.

**Technische Vorprüfung bei Erstellung dieses Patches:** Der vorhandene und erweiterte Produktivcode wurde unter Java 21 erfolgreich kompiliert (der Code ist für das in Eclipse konfigurierte Java 25 geeignet). Der echte lokale HTTP-Server wurde mit Status 200 auf `GET /`, `GET /api/abstimmungen`, Bürger-Login, Stimmabgabe, Admin-Login, Schließen und Ergebnisausgabe getestet; eine doppelte Stimmabgabe wurde mit HTTP 400 abgelehnt. **Ein Maven-/JUnit-5-Lauf sowie ein manueller Browser-Abnahmetest im aktuellen Eclipse-Projekt sind noch durchzuführen.**

**Manueller UI-Abnahmetest:** Login als Bürger, Radio-Option auswählen und abstimmen; Doppelversuch auf Ablehnung prüfen; als Admin neue Abstimmung erstellen bzw. bestehende schließen und Ergebnis freigeben; anschließend Ergebnis im Browser anzeigen. Screenshots werden erst nach Ausführung durch das Team als Nachweise beigefügt.

### 4. LLM-Unterstützung und Code-Review

Das LLM half bei der Auswahl der Webtechnologie, der Rollen-/Formularaufteilung, dem Vorschlag eines unveränderlichen DTO-Read-Models und der Ableitung von sechs Testfällen. Die Vorschläge wurden architektonisch geprüft: Besonders wichtig war, eine Nutzer-ID aus dem Browser **nicht** als Vertrauensanker für die Stimmenabgabe zu akzeptieren. Stattdessen wird die Bürger-ID nach dem Login aus dem serverseitig gespeicherten Sitzungstoken ermittelt. HTML-Ausgabe verwendet `textContent` statt ungeprüfter HTML-Injektion.

### 5. Offene Punkte und Grenzen

Die Benutzeroberfläche ist ausschließlich eine **lokale, nicht produktionsreife Hochschul-Demo**. Echte Bürgeridentifizierung, kryptographisch/verfahrensrechtlich gesichertes Wahlgeheimnis, TLS, Datenpersistenz, CSRF-/Missbrauchsbegrenzung und ein vollständiger Admin-Workflow fehlen. Admin-Erstellen/Schließen besteht aus mehreren Service-Aufrufen; bei einem Zwischenfehler können Teilschritte bereits umgesetzt sein. Die Laufzeitdaten liegen nur im RAM und gehen bei Neustart verloren. Was aber ok ist für den Start. In den späteren Aufgaben wird die Anwendung erweitet.

## Aufgabe 5 – die Reflexion über den LLM-Einsatz


Die Codequalität kann nicht allein anhand eines erfolgreichen Builds oder einzelner Kennzahlen bewertet werden. Die Analyse mit Maven und PMD ergab keine Regelverletzungen im aktivierten Regelwerk; auch CPD meldete keine Duplikate oberhalb seiner Erkennungsschwelle. Trotzdem zeigten die manuell ermittelten Metriken mögliche Verbesserungsbereiche: Beispielsweise besitzen zwei Application Services sechs beziehungsweise acht Konstruktorparameter. Das kann auf stärkere Kopplung hinweisen, ist aber nicht automatisch ein Architekturfehler.

Besonders hilfreich war die Messung der Testabdeckung mit JaCoCo. Mit 83 % Anweisungsabdeckung, etwa 86 % Zeilenabdeckung und 72 % Zweigabdeckung wurde deutlich, dass die Tests große Teile des Codes erreichen, jedoch nicht alle Entscheidungswege. Auffällig war insbesondere die Zweigabdeckung der Infrastruktur von 50 %. Daraus habe ich abgeleitet, dass zusätzliche Tests gezielt fehlende Fehler- und Randfälle behandeln sollten. Solche Tests wurden zunächst vorgeschlagen, aber noch nicht vollständig umgesetzt.

Das LLM unterstützte mich vor allem bei der Interpretation der Metriken, der Priorisierung möglicher technischer Schulden und der Entwicklung von Testideen. Bei der Frontend-Erweiterung half es außerdem, eine einfache HTML-/JavaScript-Oberfläche mit den bestehenden Java-Application-Services zu verbinden und die Änderungen in die vorhandene Projektarchitektur einzuordnen. Die Oberfläche konnte anschließend im Browser angezeigt werden.

Gleichzeitig wurde deutlich, dass KI-Vorschläge überprüft wurden und immer dann angepasst, wo es nötig war. Jedoch führte eine KI empfohlene Eclipse-Plugin-Installation zu einem Abhängigkeitskonflikt. Die Umstellung auf Maven-basierte Analyse war für das Projekt zuverlässiger. Mein Fazit ist deshalb, dass Metriken objektive Anhaltspunkte liefern und ein LLM die Entwicklung beschleunigen kann, die fachliche Bewertung, praktische Prüfung und Verantwortung für Änderungen aber bei uns bleiben.

