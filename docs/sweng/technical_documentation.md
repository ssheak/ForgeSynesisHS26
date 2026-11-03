---
layout: default
title : Technische Dokumentation
---
# Technische Dokumentation (Template)

| Version | Projektname         | Autor                                                                                              | Status | Datum      | Kommentar |
| ------- |---------------------|----------------------------------------------------------------------------------------------------| ------ |------------| --------- |
|  0.1    | Accessibility Suite | David Schirmer<br/>Juan Ceballos-Arias<br/>Ashraf Jafarli<br/>Maksymilian Hora<br/>Basile Goepfert | in Bearbeitung | 29.10.2026 | |


# 1 Einführung

# 1.1 Zweck

Ziel dieses Dokuments ist es, die technische Lösung der JabRef-Erweiterung „Accessibility Suite" zu beschreiben.
Es zeigt, wie die Erweiterung aufgebaut ist (Statik), wie die Komponenten und der User zur Laufzeit zusammenspielen (Dynamik)
und welche Regeln in Grenz- und Konfliktfällen gelten (Logik).

Das Dokument richtet sich einerseits an den Auftraggeber (Dozierende des Kurses Software Engineering), 
dem damit gezeigt wird, wie die Anforderungen aus dem Pflichtenheft umgesetzt werden sollen. Andererseits dient es den Entwicklern 
der Gruppe g04 als Referenz bei der Implementierung.
# 1.2 Beziehung zu anderen Dokumenten

Dieses Dokument baut auf dem Pflichtenheft „Accessibility Suite" (`Pflichtenheft_Accessibility_Suite.md`) auf. Die dort definierten Anforderungen (/F10/ bis /F90/) und Abnahmekriterien (/A10/ bis /A50/) bilden die Grundlage für das hier beschriebene Design. Zusätzlich wird auf die JabRef-Dokumentation verwiesen: <https://docs.jabref.org/>.

# 2. Systemübersicht

Die „Accessibility Suite" ist eine Erweiterung für JabRef, den Open-Source-Literaturverwalter für BibTeX/BibLaTeX. Ziel der Erweiterung ist es, Literaturangaben barrierefreier nutzbar zu machen, insbesondere für Personen mit Sehschwäche oder Leseschwierigkeiten sowie für User, die sich lange Abstracts lieber vorlesen lassen.

Die Erweiterung besteht aus drei Teilen:

* Ein neuer Tab „Accessibility" im Entry Editor. Er zeigt einen aus den Feldern des Eintrags zusammengesetzten englischen Satz gross an, liest ihn per Text-to-Speech vor und hebt dabei das gesprochene Wort hervor. Die Schriftgrösse kann mit den Buttons A+ und A− angepasst werden.
* Audio-Tooltips: Verweilt die Maus auf einem Button oder Icon im Hauptfenster, wird der Tooltip-Text vorgelesen.
* Ein High-Contrast-Modus für bessere Lesbarkeit.

Die zugehörigen Einstellungen (Lautstärke, Audio-Tooltips, Sprachausgabe, High-Contrast) werden in den JabRef-Preferences unter „Accessibility" verwaltet. Die Entwicklung erfolgt in Java 21 mit JavaFX; die Basisfunktionen müssen offline funktionieren.


# 3. Designziele

* Die Erweiterung soll sich nahtlos in das bestehende JabRef-Design einfügen und bestehende JabRef-Klassen (z. B. `EntryEditorTab`, `PreferencesService`) wiederverwenden, statt sie zu verändern.
* Das Design soll künftige Erweiterbarkeit gewährleisten: Neue Sprachausgaben (Engines) sollen hinzugefügt werden können, ohne den Tab oder die Tooltips anzupassen.
* Die Sprachausgabe darf die Bedienung von JabRef nie blockieren (/F90/). Sie läuft deshalb im Hintergrund.
* Die Basisfunktionen sollen offline funktionieren. Die Cloud-Sprachausgabe ist optional.
* Das Design soll eine klare Trennung von Oberfläche (GUI), Logik und Einstellungen einhalten, damit es einfach zu warten und zu testen ist.

# 4. Systemverhalten

Das gewünschte Verhalten ergibt sich aus dem Pflichtenheft und lässt sich wie folgt zusammenfassen:

* **Accessibility-Tab:** Wählt der User einen Eintrag aus und öffnet den Tab „Accessibility", wird automatisch ein englischer Satz nach dem Muster „This [Typ] titled [Titel] published by [Verlag] in [Jahr]. The abstract: [Abstract]" angezeigt. Fehlende Felder werden ausgelassen, der Satz bleibt trotzdem sinnvoll (/F20/, /F21/).
* **Vorlesen:** Ein Button startet und pausiert die Sprachausgabe. Das gerade gesprochene Wort wird im Textfeld farblich hervorgehoben (/F30/, /F40/).
* **Schriftgrösse:** Mit den Buttons A+ und A− wird die Schrift im Lesefenster vergrössert bzw. verkleinert (/F50/).
* **Audio-Tooltips:** Bleibt die Maus auf einem Button oder Icon im Hauptfenster stehen, wird der Tooltip-Text vorgelesen. Verlässt die Maus das Element, stoppt das Vorlesen (/F60/).
* **High-Contrast:** Das UI kann auf ein kontrastreiches Farbschema umgeschaltet werden (/F70/).
* **Einstellungen:** In den Preferences werden Audio-Tooltips ein- bzw. ausgeschaltet und die Lautstärke eingestellt. Optional wählt der User zwischen lokaler und Cloud-Sprachausgabe (mit API-Key) (/F80/).
* **Hintergrundbetrieb:** Die Wiedergabe blockiert die Bedienung von JabRef nicht (/F90/).

Die genauen Regeln für Sonder- und Fehlerfälle sind in Abschnitt 5.3 beschrieben.
# 5. Design

## 5.1 Statik

Das Klassendiagramm unterscheidet zwischen bestehenden JabRef-Klassen (blau, „JabRef Core") und neuen Klassen der Erweiterung (grün, „Custom Feature"). Die Erweiterung ist in drei Schichten aufgeteilt: GUI (`org.jabref.gui`), Logik (`org.jabref.logic.accessibility`) und Einstellungen (`org.jabref.preferences`).

**Genutzte JabRef-Klassen**

* `EntryEditorTab`: Abstrakte Basisklasse aller Tabs im Entry Editor. `AccessibilityTab` erbt davon und überschreibt `shouldShow()` und `bindToEntry()`, um sich in den Entry Editor einzufügen.
* `BibEntry`: Der aktuell ausgewählte Literatureintrag. Über `getField()` werden Titel, Verlag, Jahr und Abstract gelesen.
* `PreferencesService` bzw. `JabRefPreferences`: Zugriff auf die persistenten Einstellungen von JabRef.
  **Neue Klassen**

* `AccessibilityTab`: Der neue Tab im Entry Editor. Er enthält das Textfeld, den Play/Pause-Button und den High-Contrast-Schalter. Er verwendet `TextFormatter`, um den Text zu bilden, und `VoiceEngineManager`, um ihn vorzulesen. Als `VoiceReadingCallback` erhält er die Information, welches Wort gerade gesprochen wird, und markiert es.
* `TextFormatter`: Bildet aus einem `BibEntry` den Eintrags-Satz (`formatAccessibilityText()`).
* `VoiceEngineManager`: Singleton, das die aktive Sprachausgabe verwaltet. Es bietet `speak()` und `pause()` an und wählt anhand der Einstellungen die passende Engine.
* `VoiceEngine`: Abstrakte Basisklasse der Sprachausgaben mit der Methode `playText()`. Die konkreten Implementierungen sind `LocalVoiceEngine` (offline) und `CloudVoiceEngine` (externe Cloud-API, benötigt einen API-Key aus den Einstellungen).
* `VoiceReadingCallback`: Interface, über das die Engine meldet, welches Wort gerade gesprochen wird (`onWordSpoken()`). So bleibt die Engine unabhängig von der GUI.
* `GlobalAudioTooltipManager`: Utility-Klasse, die einmal beim Start auf der Haupt-Scene registriert wird. Sie erkennt, wenn die Maus auf einem Element verweilt, und lässt den Tooltip über den `VoiceEngineManager` vorlesen, sofern Audio-Tooltips aktiviert sind.
* `AccessibilityPreferences`: Kapselt alle Einstellungen der Erweiterung (Lautstärke, API-Key, Engine-Typ, High-Contrast, Audio-Tooltips) und liest bzw. speichert sie über den `PreferencesService`.
  **Zusammenspiel:** `AccessibilityTab` und `GlobalAudioTooltipManager` sind die beiden Einstiegspunkte in der GUI. Beide verwenden den `VoiceEngineManager`, der den Text an die gewählte `VoiceEngine` weitergibt. Alle Klassen lesen ihre Einstellungen ausschliesslich über `AccessibilityPreferences`.

Die Cloud-Sprachausgabe nutzt eine externe API. Die Kommunikation beschränkt sich auf das Senden des Textes und den Empfang der Audiodaten. Die Details richten sich nach der Dokumentation des gewählten Anbieters.
### UML Diagramm

```mermaid
classDiagram
    direction TB

    namespace org_jabref_model_entry {
        class BibEntry {
            +getField(field: Field) Optional~String~
        }
    }

    namespace org_jabref_preferences {
        class PreferencesService {
            <<interface>>
            +get(key: String) String
            +getBoolean(key: String) boolean
        }
        class JabRefPreferences {
            <<Singleton>>
            +getEntryEditorPreferences() EntryEditorPreferences
        }
        class AccessibilityPreferences {
            -prefs: PreferencesService
            +AccessibilityPreferences(prefs: PreferencesService)
            +getVolume() double
            +getApiKey() String
            +getEngineType() String
            +isHighContrastEnabled() boolean
            +isPlayTooltips() boolean
        }
    }

    namespace org_jabref_gui_entryeditor {
        class EntryEditorTab {
            <<abstract>>
            +shouldShow(entry: BibEntry) boolean
            #bindToEntry(entry: BibEntry) void
        }
        class AccessibilityTab {
            -textArea: TextArea
            -btnPlayPause: Button
            -toggleHighContrast: CheckBox
            +AccessibilityTab(prefs: AccessibilityPreferences, manager: VoiceEngineManager)
            +shouldShow(entry: BibEntry) boolean
            #bindToEntry(entry: BibEntry) void
            -applyHighContrast(enabled: boolean) void
        }
    }

    namespace org_jabref_gui_util {
        class GlobalAudioTooltipManager {
            <<Utility>>
            -hoverTimer: PauseTransition
            +initialize(scene: Scene, manager: VoiceEngineManager, prefs: AccessibilityPreferences) void$
        }
    }

    namespace org_jabref_logic_accessibility {
        class TextFormatter {
            +formatAccessibilityText(entry: BibEntry) String
        }
        class VoiceEngineManager {
            <<Singleton>>
            -activeEngine: VoiceEngine
            -prefs: AccessibilityPreferences
            +VoiceEngineManager(prefs: AccessibilityPreferences)
            +speak(text: String) void
            +pause() void
        }
        class VoiceReadingCallback {
            <<interface>>
            +onWordSpoken(wordIndex: int, word: String) void
        }
        class VoiceEngine {
            <<abstract>>
            +playText(text: String) void*
        }
        class LocalVoiceEngine {
            +playText(text: String) void
        }
        class CloudVoiceEngine {
            -prefs: AccessibilityPreferences
            +CloudVoiceEngine(prefs: AccessibilityPreferences)
            +playText(text: String) void
        }
    }

    %% Héritage / implémentation
    EntryEditorTab <|-- AccessibilityTab
    VoiceEngine <|-- LocalVoiceEngine
    VoiceEngine <|-- CloudVoiceEngine
    PreferencesService <|.. JabRefPreferences
    VoiceReadingCallback <|.. AccessibilityTab

    %% Associations / agrégations
    AccessibilityPreferences --> PreferencesService : wraps and reads
    AccessibilityTab --> BibEntry
    AccessibilityTab --> TextFormatter
    AccessibilityTab --> AccessibilityPreferences
    AccessibilityTab o-- VoiceEngineManager
    VoiceEngineManager o-- VoiceEngine
    VoiceEngineManager --> AccessibilityPreferences : reads settings
    CloudVoiceEngine --> AccessibilityPreferences : queries API key live
    VoiceEngine o-- VoiceReadingCallback
    GlobalAudioTooltipManager --> VoiceEngineManager
    GlobalAudioTooltipManager --> AccessibilityPreferences : checks if tooltips active

    %% Couleurs : JabRef Core (bleu) vs Custom Feature (vert)
    classDef core fill:#E3F2FD,stroke:#1565C0,color:#0D47A1
    classDef custom fill:#E8F5E9,stroke:#2E7D32,color:#1B5E20
    cssClass "BibEntry,PreferencesService,JabRefPreferences,EntryEditorTab" core
    cssClass "AccessibilityPreferences,AccessibilityTab,GlobalAudioTooltipManager,TextFormatter,VoiceEngineManager,VoiceReadingCallback,VoiceEngine,LocalVoiceEngine,CloudVoiceEngine" custom
```

## 5.2 Dynamik

An dieser Stelle sollten die dynamische Aspekte, zum Beispiel mit Hilfe von UML Sequenz-, Aktivitäts- oder Zustandsdiagrammen spezifiziert werden.

### Sequenzdiagramm

Das Sequenzdiagramm zeigt den typischen Ablauf: Der User öffnet den Accessibility-Tab, der Tab holt über `bindToEntry()` die Daten des Eintrags und zeigt den formatierten Text an. Optional passt der User in den Einstellungen die Sprachausgabe, die Stimme oder die Darstellung an, bevor der Eintrag vorgelesen wird.

## 1. Main use case: Read a bibliography entry aloud

```mermaid
sequenceDiagram
    autonumber
    actor User
    participant Tab as AccessibilityTab
    participant Entry as BibEntry
    participant Formatter as EntryTextFormatter
    participant TTS as VoiceEngine (local TTS)

    Note over User,TTS: Precondition: a bibliography is open and an entry is selected.
    User->>Tab: Open Accessibility tab
    activate Tab
    Tab->>Entry: Get entry fields (type, title, author, publisher, year, abstract)
    activate Entry
    Entry-->>Tab: Available field values
    deactivate Entry
    Tab->>Formatter: formatEntry(fields)
    activate Formatter
    alt Abstract is missing
        Formatter-->>Tab: Formatted sentence + "No abstract available"
    else Abstract is present
        Formatter-->>Tab: Formatted English sentence (omit missing optional fields)
    end
    deactivate Formatter
    Tab-->>User: Display formatted text and speaker / A+ / A- buttons
    deactivate Tab

    User->>Tab: Click speaker button
    activate Tab
    Tab->>TTS: speakAsync(formattedText, speechSettings)
    Note over Tab,TTS: Playback runs in the background and the UI stays responsive.
    deactivate Tab
    loop While playback has not finished
        TTS-->>Tab: onWordSpoken(wordPosition)
        activate Tab
        Tab-->>User: Highlight current word
        deactivate Tab
        opt User clicks A+ or A- during playback
            User->>Tab: Increase / decrease font size
            activate Tab
            Tab-->>User: Redraw text at selected font size
            deactivate Tab
        end
        opt User clicks speaker button to pause
            User->>Tab: Pause playback
            Tab->>TTS: pause()
            TTS-->>Tab: onPaused()
            opt User clicks speaker button to resume
                User->>Tab: Resume playback
                Tab->>TTS: resume()
            end
        end
    end
    TTS-->>Tab: onPlaybackFinished()
    Tab-->>User: Stop highlighting and update speaker control
```

## 2. Preferences and high contrast:

```mermaid
sequenceDiagram
    autonumber
    actor User
    participant Prefs as AccessibilityPreferencesUI
    participant Settings as AccessibilitySettings
    participant Tab as AccessibilityTab
    participant TTS as VoiceEngine
    participant UI as JabRefUI

    User->>Prefs: Open Options > Preferences > Accessibility
    Prefs->>Settings: loadSettings()
    Settings-->>Prefs: volume, speed, audioTooltipsEnabled, highContrast
    Prefs-->>User: Display current settings

    opt User changes volume or speech speed
        User->>Prefs: Change volume / speed
        Prefs->>Settings: saveAudioSettings(volume, speed)
        Settings-->>Prefs: Saved
        Prefs->>TTS: applyAudioSettings(volume, speed)
    end
    opt User enables or disables audio tooltips
        User->>Prefs: Toggle audio tooltips
        Prefs->>Settings: setAudioTooltipsEnabled(enabled)
        Settings-->>Prefs: Saved
    end
    opt User enables or disables high contrast
        User->>Prefs: Toggle high contrast
        Prefs->>Settings: setHighContrast(enabled)
        Settings-->>Prefs: Saved
        Prefs->>UI: applyHighContrastTheme(enabled)
        UI->>Tab: Refresh Accessibility tab appearance
        UI-->>User: Display updated contrast
    end
```

## 3. Audio tooltips across JabRef's main window:

```mermaid
sequenceDiagram
    autonumber
    actor User
    participant UI as JabRefUI (buttons and icons)
    participant Handler as TooltipHandler
    participant Settings as AccessibilitySettings
    participant TTS as VoiceEngine

    Note over User,TTS: Applies to buttons/icons throughout JabRef's main window.
    User->>UI: Hover over a button or icon
    UI->>Handler: onMouseEnter(tooltipText)
    Handler->>Settings: areAudioTooltipsEnabled()
    Settings-->>Handler: enabled
    alt Audio tooltips enabled AND pointer stays long enough
        Handler->>TTS: speakAsync(tooltipText)
        Note over Handler,TTS: Voice runs without blocking UI operations.
        opt User moves pointer away
            User->>UI: Move pointer away
            UI->>Handler: onMouseExit()
            Handler->>TTS: stopTooltipSpeech()
        end
    else Tooltips disabled OR hover too short
        Note over Handler: Do not start speech.
    end
```


### Aktivitätsdiagramm

Das Aktivitätsdiagramm beschreibt, wie `TextFormatter` den Eintrags-Satz aufbaut. Jeder Teil (Titel, Verlag, Jahr, Abstract) ist optional; fehlt ein Feld, wird er ausgelassen bzw. durch einen festen Hinweis ersetzt (/F21/).

``` mermaid
flowchart TD
A([Start])
B[Read BibEntry fields]
C[Convert LaTeX to Unicode]
D[Determine readable entry type]
E{Title available?}
F[Append title]
G[Append 'without title']
H{Publisher available?}
I[Append publisher]
J{Year or date available?}
K[Append year or date]
L{Abstract available?}
M[Append abstract]
N[Append 'No abstract available']
O([Return formatted sentence])

    A --> B --> C --> D --> E
    E -->|Yes| F --> H
    E -->|No| G --> H
    H -->|Yes| I --> J
    H -->|No| J
    J -->|Yes| K --> L
    J -->|No| L
    L -->|Yes| M --> O
    L -->|No| N --> O
```


### Zustandsdiagramm

Das Aktivitätsdiagramm beschreibt, wie `TextFormatter` den Eintrags-Satz aufbaut. Jeder Teil (Titel, Verlag, Jahr, Abstract) ist optional; fehlt ein Feld, wird er ausgelassen bzw. durch einen festen Hinweis ersetzt (/F21/).

```mermaid
stateDiagram-v2
    direction TB

    [*] --> IDLE

    state "IDLE" as IDLE
    state "LOADING" as LOADING
    state "PLAYING" as PLAYING
    state "PAUSED" as PAUSED

    IDLE --> LOADING : Play clicked / start synthesis

    LOADING --> PLAYING : Speech started
    LOADING --> IDLE : Error / show error message
    LOADING --> IDLE : Stop or entry changed

    PLAYING --> PAUSED : Pause clicked / pause speech
    PLAYING --> IDLE : Speech finished / clear highlight
    PLAYING --> IDLE : Stop or entry changed / clear highlight

    PAUSED --> LOADING : Resume clicked / restart from last word
    PAUSED --> IDLE : Stop or entry changed / clear highlight

    note right of IDLE
        No active entry playback.
        Audio tooltips are allowed.
    end note

    note right of PLAYING
        Speech runs in background.
        Current spoken word is highlighted.
        Audio tooltips are ignored.
    end note

    note right of PAUSED
        Last highlighted word stays selected.
        Audio tooltips are ignored.
    end note
```


## 5.3 Logik

Die folgenden Einschränkungen gelten zusätzlich zu den Diagrammen. Sie legen fest, was das System in Grenz- und Konfliktfällen tun muss.

### A. Bildung des Eintrags-Satzes

- `TextFormatter.formatAccessibilityText()` bildet den Satz ausschliesslich aus dem aktuell ausgewählten `BibEntry`. Gleiche Felder ergeben immer denselben Satz.
- Feldwerte werden vor dem Einsetzen bereinigt: LaTeX-Befehle und geschweifte Klammern werden entfernt bzw. in Unicode umgewandelt (`{\"o}` → „ö“), damit die Sprachausgabe keine Steuerzeichen vorliest.
- Der Eintragstyp wird unverändert als Typname eingesetzt (z. B. „article“, „book“, „inproceedings“). Eine Übersetzung ist nicht nötig, da die Sprachausgabe diese Namen ausreichend gut ausspricht.
- Das Jahr stammt aus dem Feld `year`; fehlt es, wird das Jahr aus `date` verwendet.
- Jeder Satzteil ist optional. Fehlt ein Feld, entfällt der ganze zugehörige Satzteil inklusive Präposition (kein „published by in 1994“). Fehlt der Titel, lautet der Satzanfang „This [Typ] without title“. Fehlt der Abstract, endet der Text mit „No abstract available.“
- Der Satz wird in `bindToEntry()` neu gebildet, sobald ein anderer Eintrag ausgewählt wird oder sich ein Feld des angezeigten Eintrags ändert.

### B. Wiedergabe und Highlighting

- Es gibt pro JabRef-Instanz genau eine aktive Sprachausgabe: `VoiceEngineManager` ist ein Singleton und hält genau eine `activeEngine`. Startet eine neue Wiedergabe, wird eine laufende zuerst gestoppt.
- Die Vorlese-Wiedergabe im `AccessibilityTab` hat Vorrang vor Audio-Tooltips. Solange der Tab vorliest oder pausiert ist, liest `GlobalAudioTooltipManager` keine Tooltips vor.
- `VoiceEngine.playText()` läuft auf einem Hintergrund-Thread und darf den JavaFX-Thread nie blockieren. `onWordSpoken()` wird aus diesem Thread aufgerufen. Änderungen an der Oberfläche (Markierung in `textArea`, Symbol von `btnPlayPause`) erfolgen deshalb ausschliesslich über `Platform.runLater`.
- Gesprochen wird genau der Text in `textArea`. Der `wordIndex` in `onWordSpoken()` bezieht sich auf die Wörter dieses Textes, getrennt an Leerzeichen. Der Tab rechnet den Index in eine Zeichenposition um, damit auch mehrfach vorkommende Wörter korrekt markiert werden. Ein Index ausserhalb des Textes wird ignoriert, statt einen Fehler auszulösen.
- Es ist höchstens ein Wort gleichzeitig hervorgehoben. Am Textende oder beim Stoppen wird die Markierung entfernt; beim Pausieren bleibt sie stehen.
- Nur der `AccessibilityTab` ist als `VoiceReadingCallback` registriert. Beim Vorlesen eines Tooltips wird kein Highlighting im Tab ausgelöst.
- Ein Klick auf `btnPlayPause` während der Wiedergabe ruft `pause()` auf. Ein erneuter Klick setzt am Anfang des zuletzt markierten Wortes fort. Wurde der Eintrag während der Pause gewechselt oder geändert, ist die Pausenposition ungültig und die Wiedergabe beginnt von vorne.
- Ist `autoPlay` aktiv, startet die Wiedergabe beim Öffnen des Tabs automatisch. Sonst startet sie nur per Klick.
- Eine Änderung der Lautstärke wirkt erst ab der nächsten gestarteten Wiedergabe.

### C. Audio-Tooltips

- Ein Tooltip wird nur vorgelesen, wenn `playTooltips` aktiv ist, der Tooltip-Text nicht leer ist und die Maus mindestens 500 ms auf dem Element verweilt (`hoverTimer`).
- Verlässt die Maus das Element, wird `hoverTimer` abgebrochen und ein laufendes Vorlesen sofort gestoppt. Derselbe Tooltip wird erst wieder vorgelesen, nachdem die Maus das Element verlassen und erneut betreten hat.
- Wechselt die Maus direkt auf ein anderes Element, wird der alte Tooltip abgebrochen, bevor der neue beginnt.
- `GlobalAudioTooltipManager.initialize()` wird genau einmal beim Start von JabRef auf der Haupt-Scene aufgerufen.

### D. Darstellung

- Die Schriftgrösse in `textArea` liegt zwischen 12 und 36 pt, Standard 18 pt, Schrittweite 2 pt. An der Unter- bzw. Obergrenze ist der entsprechende Button (A− bzw. A+) deaktiviert.
- Der Zustand von `toggleHighContrast` und `highContrastEnabled` in `AccessibilityPreferences` stimmen immer überein. Eine Änderung an einer Stelle wird sofort an der anderen übernommen.
- Im High-Contrast-Modus erreichen alle Text-/Hintergrund-Kombinationen ein Kontrastverhältnis von mindestens 7:1 (WCAG AAA).
- Die Highlight-Farbe muss in beiden Modi vom normalen Text unterscheidbar sein. Im High-Contrast-Modus wird das Wort zusätzlich unterstrichen, damit die Markierung nicht nur über Farbe erkennbar ist.

### E. Einstellungen und Fehlerfälle

- Die Lautstärke wird in den Preferences über einen Schieberegler von 0 bis 100 % eingestellt (Standard 80 %). Dadurch können keine ungültigen Werte eingegeben werden.
- Alle Werte in `AccessibilityPreferences` bleiben über einen Neustart von JabRef erhalten.
- `engineType` bestimmt, ob `LocalVoiceEngine` oder `CloudVoiceEngine` verwendet wird. Standard ist die lokale Engine, damit die Basisfunktionen offline funktionieren.
- Ist `CloudVoiceEngine` gewählt, aber `apiKey` leer oder ungültig oder keine Verbindung vorhanden, zeigt JabRef eine Fehlermeldung mit der Ursache (z. B. „API-Key fehlt oder ist ungültig“ bzw. „Keine Verbindung zum Cloud-Dienst“). Es erfolgt kein automatischer Wechsel auf `LocalVoiceEngine`, damit der User erkennt, dass die Cloud-Einstellungen geprüft werden müssen; `btnPlayPause` kehrt in den Ausgangszustand zurück.
- Ist kein Audiogerät verfügbar oder schlägt die Sprachausgabe fehl, zeigt JabRef eine Fehlermeldung. `btnPlayPause` kehrt in den Ausgangszustand zurück, und JabRef darf dabei nicht abstürzen.
