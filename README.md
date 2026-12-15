# ForgeSynesisHS26

## Mitglieder

- Jasra Mohamed Yoosuf
- Erind Shima
- Shahriar Sheak
- Bavan Sivaloganathan 

## 2. Projektbeschreibung

Forge Synesis ist eine Erweiterung für JabRef, welche die Verwaltung
wissenschaftlicher Literatur mit aktivem Lernen verbindet. Die Erweiterung
ermöglicht es, Inhalte aus wissenschaftlichen Publikationen und
bibliografischen Einträgen in strukturierte Lernkarten (Flashcards)
umzuwandeln.

Mithilfe der Google Gemini API werden relevante Konzepte, Definitionen,
Fakten und zentrale Aussagen aus ausgewählten wissenschaftlichen
Dokumenten identifiziert und in kompakte Frage-Antwort-Lernkarten
umgewandelt.

Das Ziel von Forge Synesis ist es, die Wissensextraktion aus
wissenschaftlicher Literatur effizienter und zugänglicher zu gestalten.
Durch die direkte Integration in JabRef können Benutzer Literatur nicht
nur sammeln und verwalten, sondern deren Inhalte auch gezielt erlernen
und wiederholen, ohne zwischen verschiedenen Anwendungen wechseln
zu müssen.

Forge Synesis soll den eigenständigen Lernprozess unterstützen und
nicht ersetzen. Die künstliche Intelligenz übernimmt die Erstellung
der Lernmaterialien, während die Benutzer weiterhin für die Überprüfung
und das Verständnis der generierten Inhalte verantwortlich sind.

## 3. Funktionsumfang

- Automatische Generierung von Lernkarten aus wissenschaftlichen
  Dokumenten.
- KI-gestützte Identifikation relevanter Konzepte und Informationen.
- Erstellung strukturierter Frage-Antwort-Lernkarten.
- Direkte Integration in die Benutzeroberfläche von JabRef.
- Automatische Aktualisierung der Bibliotheksvorschau.
- Konfiguration der Sprache, Anzahl und Schwierigkeit der Lernkarten.
- Möglichkeit zur Eingabe zusätzlicher Anweisungen für die Generierung.
- Verwaltung und Löschung von Lernkartensammlungen (Decks).
- Interaktiver Lernmodus zur Wiederholung generierter Lernkarten.
- Lokale Speicherung von Decks im JSON-Format.
- Import bereits erstellter Decks.

## 4. Voraussetzungen und Einrichtung

### 4.1 Technische Voraussetzungen

- Funktionsfähige JabRef-Entwicklungsumgebung
- Java 21
- Gradle
- Gültiger Google Gemini API-Key
- Aktive Internetverbindung für die Generierung von Lernkarten

### 4.2 Gemini API-Key erstellen

Für die Generierung von Lernkarten benötigt Forge Synesis einen
persönlichen Google Gemini API-Key. Dieser wird nicht mit der Anwendung
mitgeliefert und muss vom Benutzer selbst erstellt und konfiguriert
werden.

1. [Google AI Studio](https://aistudio.google.com/apikey) öffnen.
2. Mit einem Google-Konto anmelden.
3. Einen neuen API-Key erstellen.
4. Den generierten API-Key kopieren.

### 4.3 API-Key in IntelliJ IDEA konfigurieren

Damit Forge Synesis auf die Gemini API zugreifen kann, muss der API-Key
als Umgebungsvariable (Environment Variable) hinterlegt werden.

1. Das Projekt in IntelliJ IDEA öffnen.
2. Im Menü **Run → Edit Configurations** auswählen.
3. Die entsprechende Run Configuration von JabRef auswählen.
4. Unter **Environment variables** folgende Umgebungsvariable hinzufügen:

   `GOOGLE_API_KEY=api-key`

5. `api-key` durch den zuvor generierten persönlichen API-Key ersetzen.
6. Die Konfiguration mit **Apply** und **OK** speichern.
7. JabRef über die konfigurierte Run Configuration starten.

Diese Konfiguration muss nur einmalig vorgenommen werden, sofern
dieselbe Run Configuration weiterhin verwendet wird und der API-Key
gültig bleibt.


## 5. Benutzeranleitung

### 5.1 Forge Synesis öffnen

1. JabRef starten.
2. Eine Bibliothek mit den gewünschten bibliografischen Einträgen öffnen.
3. Die Tastenkombination `Alt + 2` drücken, um Forge Synesis zu öffnen.

Forge Synesis orientiert sich an der aktuell geöffneten Bibliothek.
Die verfügbaren Einträge werden in der Vorschau angezeigt. Änderungen
innerhalb der Bibliothek werden automatisch erkannt und die Vorschau
entsprechend aktualisiert.

### 5.2 Lernkarten konfigurieren

Vor der Generierung können verschiedene Parameter festgelegt werden:

| Parameter | Optionen | Beschreibung |
| --- | --- | --- |
| Sprache | Deutsch / Englisch | Sprache der generierten Lernkarten |
| Anzahl | 10 / 20 | Anzahl der zu generierenden Lernkarten |
| Schwierigkeit | Easy / Hard | Schwierigkeitsgrad der Lernkarten |
| Zusätzlicher Prompt | Freitext (optional) | Zusätzliche Anweisungen für die KI |

Der zusätzliche Prompt ermöglicht es, die Generierung gezielt zu
beeinflussen. Beispielsweise können bestimmte Kapitel, Konzepte oder
Definitionen besonders berücksichtigt werden.

Beispiel für einen zusätzlichen Prompt:

> Konzentriere dich auf die zentralen Definitionen und mathematischen
> Grundlagen des Dokuments.

Die Eingabe eines zusätzlichen Prompts ist optional. Lernkarten können
auch ausschliesslich anhand der ausgewählten Dokumente und der
festgelegten Parameter generiert werden.

### 5.3 Lernkarten generieren

1. Die gewünschten Einträge beziehungsweise Dokumente auswählen.
2. Die Generierungsparameter festlegen.
3. Optional zusätzliche Anweisungen eingeben.
4. Auf die Schaltfläche **Forge** klicken.
5. Warten, bis die Verarbeitung durch die Gemini API abgeschlossen ist.

Nach erfolgreicher Generierung erscheint das erstellte Deck in der
Deck-Übersicht (Deck Preview).

Die Dauer der Generierung kann abhängig vom Umfang der Dokumente,
der Anzahl der Lernkarten und der Antwortzeit der Gemini API variieren.

### 5.4 Decks verwalten

In der Deck-Übersicht können die generierten Lernkartensammlungen
verwaltet werden.

Folgende Aktionen stehen zur Verfügung:

- Anzeigen vorhandener Decks.
- Auswählen eines Decks für den Lernmodus.
- Löschen nicht mehr benötigter Decks.
- Importieren bereits gespeicherter Decks.

### 5.5 Lernmodus

Der Lernmodus ermöglicht es, die generierten Lernkarten aktiv zu
wiederholen und das eigene Wissen zu überprüfen.

Hierzu wird ein Deck aus der Deck-Übersicht ausgewählt und der
Lernmodus gestartet.

Die Lernkarten werden als Frage-Antwort-Paare präsentiert. Benutzer
können zunächst versuchen, die angezeigte Frage selbstständig zu
beantworten, bevor sie die zugehörige Antwort aufdecken.

Durch die wiederholte Auseinandersetzung mit den Fragen wird das
Prinzip des Active Recall unterstützt.

## 6. Speicherung und Import von Decks

### 6.1 Lokale Speicherung

Die generierten Lernkartensammlungen werden lokal im Benutzerverzeichnis
gespeichert.

Der dafür vorgesehene Ordner lautet:

`~/ForgeSynesis/`

Unter Windows befindet sich dieser beispielsweise unter:

`C:\Users\<Benutzername>\ForgeSynesis\`

Unter Linux und macOS befindet sich der Ordner entsprechend im
Home-Verzeichnis des Benutzers.

Die Decks werden als JSON-Dateien gespeichert. Dadurch bleiben bereits
generierte Lernkarten auch nach dem Beenden von JabRef erhalten.

### 6.2 Import bestehender Decks

Bereits gespeicherte Decks können in einer neuen Sitzung erneut in
Forge Synesis geladen werden.

1. JabRef und Forge Synesis öffnen.
2. Die Deck-Übersicht öffnen.
3. Die Importfunktion auswählen.
4. Zum Speicherort der gewünschten JSON-Datei navigieren.
5. Die entsprechende JSON-Datei auswählen und importieren.

Nach erfolgreichem Import steht das Deck wieder zur Verfügung und
kann im Lernmodus verwendet werden.

### 6.3 Sicherung und Austausch von Decks

Durch die Speicherung im JSON-Format können die Lernkartensammlungen
unabhängig von der aktuellen JabRef-Sitzung aufbewahrt werden.

Die JSON-Dateien können:

- Als Sicherungskopie aufbewahrt werden.
- Auf andere Geräte übertragen werden.
- Mit anderen Benutzern ausgetauscht werden.
- In zukünftigen Sitzungen erneut importiert werden.

## 7. Verwendete Technologien

| Technologie | Verwendungszweck |
| --- | --- |
| Java | Implementierung der Erweiterung und Anwendungslogik |
| JavaFX | Erstellung der grafischen Benutzeroberfläche |
| FXML | Deklarative Beschreibung der Benutzeroberfläche |
| CSS | Gestaltung der Benutzeroberfläche |
| Gradle | Build-System und Abhängigkeitsverwaltung |
| Google Gemini API | KI-gestützte Generierung von Lernkarten |
| JSON | Persistente Speicherung von Lernkartensammlungen |
| JabRef | Basisanwendung und Verwaltung wissenschaftlicher Literatur |

## 8. Softwarearchitektur

Forge Synesis ist in die bestehende Architektur von JabRef integriert.

Die Erweiterung unterteilt sich konzeptionell in folgende Komponenten:

- **Benutzeroberfläche:** Darstellung der Bibliotheksvorschau,
  Konfiguration der Generierungsparameter und Interaktion mit dem
  Benutzer.

- **Generierungsservice:** Verarbeitung der Benutzereingaben und
  Kommunikation mit der Google Gemini API.

- **Datenmodell:** Repräsentation einzelner Lernkarten,
  Lernkartensammlungen und Generierungsparameter.

- **Deck-Verwaltung:** Verwaltung, Speicherung, Import und Löschung
  von Lernkartensammlungen.

- **Lernmodus:** Darstellung und Wiederholung der generierten
  Lernkarten.

### 8.1 Datenfluss

Der grundlegende Ablauf der Lernkartengenerierung lässt sich wie
folgt zusammenfassen:

1. Auswahl der Dokumente aus der JabRef-Bibliothek.
2. Festlegung der Generierungsparameter.
3. Erstellung einer Anfrage an die Gemini API.
4. Verarbeitung der ausgewählten Inhalte durch das KI-Modell.
5. Verarbeitung der API-Antwort und Erstellung der Lernkarten.
6. Zusammenfassung der Lernkarten zu einem Deck.
7. Lokale Speicherung und Anzeige in der Deck-Übersicht.
8. Verwendung des Decks im Lernmodus.

## 9. Fehlerbehandlung

Sollte die Generierung von Lernkarten nicht erfolgreich sein, können
unter anderem folgende Ursachen vorliegen:

| Problem | Mögliche Lösung |
| --- | --- |
| Fehlender oder ungültiger API-Key | Umgebungsvariable überprüfen |
| Keine Internetverbindung | Netzwerkverbindung überprüfen |
| Gemini API nicht erreichbar | Generierung zu einem späteren Zeitpunkt erneut versuchen |
| Keine Dokumente ausgewählt | Gewünschte Bibliothek und Einträge überprüfen |
| JSON-Datei kann nicht importiert werden | Dateiformat und Dateiinhalt überprüfen |
| API-Kontingent überschritten | Verfügbares API-Kontingent in Google AI Studio überprüfen |

## 10. Datenschutz und KI-generierte Inhalte

Die Generierung der Lernkarten erfolgt mithilfe eines externen
KI-Dienstes. Die zur Generierung benötigten Dokumentinhalte und
Anweisungen werden zur Verarbeitung an die Google Gemini API
übermittelt.

Benutzer sollten daher darauf achten, keine vertraulichen oder
sensiblen Dokumente ohne entsprechende Berechtigung verarbeiten
zu lassen.

Die generierten Lernkartensammlungen werden lokal auf dem Gerät
gespeichert.

Da KI-generierte Inhalte fehlerhaft oder unvollständig sein können,
sollten die Lernkarten vor ihrer Verwendung auf fachliche Korrektheit
überprüft werden.

## 11. Einschränkungen

- Für die Generierung neuer Lernkarten ist eine aktive
  Internetverbindung erforderlich.
- Ein gültiger persönlicher Gemini API-Key wird vorausgesetzt.
- Die Generierung ist von der Verfügbarkeit der Google Gemini API
  abhängig.
- Die Nutzung kann durch API-Kontingente eingeschränkt sein.
- Die Qualität der Lernkarten hängt unter anderem von den
  bereitgestellten Dokumenten und den gewählten Parametern ab.
- KI-generierte Antworten können fachliche Ungenauigkeiten enthalten.
- Die Dauer der Generierung kann variieren.

## 12. Erweiterungsmöglichkeiten

Forge Synesis bietet eine Grundlage für weitere Funktionen, welche
zukünftig implementiert werden könnten:

- Spaced Repetition mit individuellen Wiederholungsintervallen.
- Statistiken zum persönlichen Lernfortschritt.
- Unterstützung weiterer KI-Modelle.
- Zusätzliche Konfigurationsmöglichkeiten für die Lernkartengenerierung.
- Export in externe Lernplattformen wie Anki.
- Kategorisierung und Organisation von Lernkartensammlungen.
- Synchronisation von Decks zwischen mehreren Geräten.

## 13. Projektkontext

Forge Synesis wurde im Rahmen der Lehrveranstaltung Software
Engineering im Herbstsemester 2026 an der Universität Basel
entwickelt.

Das Projekt verbindet die praktische Softwareentwicklung mit der
Integration künstlicher Intelligenz in eine bestehende
Open-Source-Anwendung.