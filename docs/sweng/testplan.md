---
layout: default
title : Testplan
---
# Testplan

| Version | Projektname         | Autor                                                                                              | Status         | Datum      | Kommentar |
| ------- | ------------------- | -------------------------------------------------------------------------------------------------- | -------------- | ---------- | --------- |
| 0.1     | Accessibility Suite | David Schirmer<br/>Juan Ceballos-Arias<br/>Ashraf Jafarli<br/>Maksymilian Hora<br/>Basile Goepfert | in Bearbeitung | 10.11.2026 | Abschnitte 1 bis 6 |


# 1. Einführung

Die „Accessibility Suite“ ist eine Erweiterung für JabRef, den Open-Source-Literaturverwalter für BibTeX/BibLaTeX. Sie macht Literaturangaben einfacher nutzbar für alle durch folgenden Features: Ein neuer Tab „Accessibility“ im Entry Editor zeigt einen aus den Feldern des Eintrags gebildeten englischen Satz gross an und liest ihn per Text-to-Speech vor, wobei das gesprochene Wort hervorgehoben wird. Dazu kommen Audio-Tooltips im Hauptfenster, ein High-Contrast-Modus und eigene Einstellungen unter *Options → Preferences → Accessibility*.

## 1.1 Zweck

Dieser Testplan beschreibt, wie die Accessibility Suite getestet wird: welche Komponenten und Anforderungen geprüft werden, mit welchem Vorgehen (automatisierte Unittests oder manuelle Tests über die Oberfläche) und welche Hard- und Software dafür nötig ist.

Das Dokument richtet sich an zwei Zielgruppen:

* **Internes Testteam (Gruppe g04):** Die Gruppenmitglieder, die gemäss Projektplan die Tests schreiben und durchführen (Arbeitspakete T22 bis T24 sowie die End-to-End-Abnahme T26). Der Testplan dient als verbindliche Anleitung, damit Tests auch von jemandem durchgeführt werden können, der die jeweilige Komponente nicht selbst entwickelt hat.

* **Externe Teams:** Zeigt, wie die Anforderungen und Abnahmekriterien aus dem Pflichtenheft erfüllt sind, und dient auch als Anleitung zur Durchführung der nötigen Tests.

## 1.2 Beziehung zu anderen Dokumenten

Der Testplan stützt sich auf folgende Dokumente der Gruppe g04:

* **Pflichtenheft „Accessibility Suite“** (`Pflichtenheft_Accessibility_Suite.md`): Die funktionalen Anforderungen /F10/ bis /F90/ legen fest, *was* getestet wird. Die Abnahmekriterien /A10/ bis /A50/ bilden die Grundlage der Funktionstests und der abschliessenden Abnahme. Die Use-Cases im Anhang dienen als Vorlage für die End-to-End-Testabläufe.
* **Technische Dokumentation** (`technical_documentation.md`): Abschnitt 5.1 (Statik) beschreibt die Klassen, die in Modultests einzeln geprüft werden. Die Diagramme in Abschnitt 5.2 (Dynamik) definieren die erwarteten Abläufe, insbesondere die Wiedergabezustände IDLE, LOADING, PLAYING und PAUSED. Abschnitt 5.3 (Logik, auch als `Abschnitt_zur_Logik_des_Systems.md`) legt die Regeln für Grenz- und Fehlerfälle fest, z. B. fehlende Felder, Grenzen der Schriftgrösse (12 bis 36 pt), die Verweildauer von 500 ms bei Tooltips oder das Verhalten bei ungültigem API-Key. Diese Regeln liefern die erwarteten Ergebnisse der Testfälle.
* **Projektplan** (`Projektplan_Accessibility_Suite_g04.xlsx`): Er legt fest, wann und von wem getestet wird (T22: Unittests Satzbau, T23: Tests der Wiedergabe, T24: UI-Tests, T26: Abnahme anhand /A10/ bis /A50/, T27: Barrierefreiheitscheck und Regressionen).
* **JabRef-Dokumentation:** <https://docs.jabref.org/> für das Verhalten von JabRef aus Sicht der User, <https://devdocs.jabref.org/> für den Aufbau des Projekts und die bestehenden Testkonventionen, an die sich die neuen Tests halten.

# 2. Systemübersicht

Die Accessibility Suite fügt sich an vier Stellen in JabRef ein: als neuer Tab im Entry Editor (`AccessibilityTab`, Unterklasse von `EntryEditorTab`), als globaler Listener auf der Haupt-Scene (`GlobalAudioTooltipManager`), als neue Einstellungen (`AccessibilityPreferences`, gespeichert über den bestehenden `PreferencesService`) und als zusätzliches High-Contrast-Stylesheet, das über den bestehenden `ThemeManager` geladen wird. Die Erweiterung ist in die Schichten GUI, Logik und Einstellungen getrennt. Diese Trennung bestimmt, was automatisiert und was manuell getestet wird.

| Komponente | Aufgabe | Schwerpunkt der Tests |
| ---------- | ------- | --------------------- |
| `TextFormatter` | Bildet aus einem `BibEntry` den Eintrags-Satz. | Reine Logik ohne Oberfläche, daher vollständig über automatisierte Unittests prüfbar: vollständige Einträge, jedes fehlende Feld einzeln und kombiniert, LaTeX-Bereinigung, Jahr aus `date` statt `year` (/F20/, /F21/). |
| `VoiceEngineManager` | Singleton, verwaltet die aktive Sprachausgabe und den Wiedergabezustand. | Zustandswechsel (Start, Pause, Fortsetzen, Stopp), Vorrang der Wiedergabe vor Tooltips, Auswahl der Engine gemäss Einstellungen. Automatisiert testbar mit einer Test-Engine, die keinen Ton ausgibt (/F30/, /F90/). |
| `VoiceEngine`, `LocalVoiceEngine`, `CloudVoiceEngine` | Wandeln Text in Audio um und melden gesprochene Wörter über `VoiceReadingCallback`. | Die tatsächliche Tonausgabe und die Synchronität des Highlightings werden manuell geprüft. Die Fehlerbehandlung der Cloud-Engine (fehlender oder ungültiger API-Key, keine Verbindung) wird mit simulierter Verbindung automatisiert geprüft. |
| `AccessibilityTab` | Zeigt Satz, Play/Pause-Button, A+/A− und High-Contrast-Schalter; markiert das gesprochene Wort. | Umrechnung von `wordIndex` in Textposition und Grenzen der Schriftgrösse sind automatisiert testbar. Darstellung, Highlighting und Bedienbarkeit während der Wiedergabe werden manuell über die Oberfläche getestet (/F10/, /F40/, /F50/). |
| High-Contrast-Stylesheet (neue CSS-Datei) | Redefiniert die Farbvariablen von JabRef (`-color-*` ab JabRef 6, `-jr-*` in JabRef 5.x) mit kontrastreichen Werten. Wird beim Aktivieren des Modus über den `ThemeManager` zu allen Scenes hinzugefügt und beim Deaktivieren wieder entfernt. | Dass das Stylesheet beim Umschalten geladen bzw. entfernt wird, ist automatisiert prüfbar. Die Wirkung auf die Oberfläche wird manuell geprüft: Es muss das gesamte Hauptfenster umfärben, nicht nur den Tab, und alle Text-/Hintergrund-Kombinationen müssen ein Kontrastverhältnis von mindestens 7:1 erreichen. Besonders geprüft werden Elemente, bei denen eine Farbvariable zugleich als Text- und als Hintergrundfarbe dient (z. B. `-color-accent` bei Links und angekreuzten Checkboxen); dort sind zusätzliche gezielte CSS-Regeln nötig (/F70/). |
| `GlobalAudioTooltipManager` | Liest Tooltips vor, wenn die Maus lange genug auf einem Element verweilt. | Verweildauer, Abbruch beim Verlassen und schneller Wechsel zwischen Elementen. Weil echtes Mausverhalten nötig ist, überwiegend manuell (/F60/). |
| `AccessibilityPreferences` | Hält alle Einstellungen der Erweiterung. | Speichern und Laden über den `PreferencesService`, Standardwerte, Erhalt über einen Neustart. Automatisiert mit einem simulierten `PreferencesService` (/F80/). |

Von JabRef selbst werden `EntryEditorTab`, `BibEntry` und `PreferencesService` genutzt, aber nicht getestet. Sie gelten als gegeben. Dass die neuen Klassen korrekt mit ihnen zusammenarbeiten, wird in den Integrationstests und den manuellen Funktionstests geprüft.

Für die High-Contrast-Tests ist hilfreich, dass JabRef ein CSS-Stylesheet unter *File > Preferences > General* auch als *Custom theme* laden kann und Änderungen an der Datei während der Laufzeit übernimmt. So lassen sich die Farbwerte prüfen und anpassen, bevor die Integration über den `ThemeManager` fertig ist.

Für die Tests ist ausserdem wichtig, dass `VoiceEngine` eine austauschbare Abstraktion ist: Eine Test-Engine kann `onWordSpoken()` und das Ende der Wiedergabe gezielt auslösen, ohne Ton auszugeben. Dadurch lassen sich die Abläufe aus Abschnitt 5.2 der technischen Dokumentation auch ohne Audiogerät reproduzierbar testen.

# 3. Merkmale

## 3.1 Zu testende Merkmale (Features / Funktionen)

### 3.1.1 Funktionale Anforderungen

Getestet werden alle funktionalen Anforderungen aus dem Pflichtenheft. Jede Anforderung wird durch mindestens einen Funktionstest abgedeckt; wo die Logik von der Oberfläche getrennt ist, kommen Modultests hinzu. Die erwarteten Ergebnisse für Grenz- und Fehlerfälle stammen aus Abschnitt 5.3 (Logik) der technischen Dokumentation.

| ID | Anforderung (Kurzform) | Modultests | Funktionstest | Abnahmekriterium |
| -- | ---------------------- | :--------: | :-----------: | ---------------- |
| /F10/ | Tab „Accessibility“ im Entry Editor | – | ja | /A10/ |
| /F20/ | Englischer Satz aus den Feldern des Eintrags | ja | ja | /A10/ |
| /F21/ | Sinnvoller Satz bei fehlenden Feldern | ja | ja | /A10/ |
| /F30/ | Vorlesen starten und pausieren | ja | ja | /A20/ |
| /F40/ | Hervorheben des gesprochenen Wortes | ja | ja | /A20/ |
| /F50/ | Schriftgrösse mit A+ und A− anpassen | ja | ja | /A30/ |
| /F60/ | Audio-Tooltips im Hauptfenster | ja | ja | /A40/ |
| /F70/ | Umschaltbarer High-Contrast-Modus | ja | ja | /A50/ |
| /F80/ | Einstellungen für Audio-Tooltips, Sprechgeschwindigkeit und Lautstärke | ja | ja | /A40/ |
| /F90/ | Wiedergabe im Hintergrund, keine Blockade der Bedienung | ja | ja | – (Funktionstest) |

Zusätzlich zu den Anforderungen werden die Regeln aus der Logik der technischen Dokumentation geprüft, insbesondere:

* LaTeX-Bereinigung der Feldwerte und Jahr aus `date`, wenn `year` fehlt.
* Vorrang der Wiedergabe im Tab vor Audio-Tooltips und Stopp der Wiedergabe beim Wechsel des Eintrags.
* Fortsetzen nach einer Pause am zuletzt markierten Wort und korrekte Markierung mehrfach vorkommender Wörter.
* Grenzen der Schriftgrösse (12 bis 36 pt) und Verweildauer der Tooltips (500 ms).
* Erhalt aller Einstellungen über einen Neustart von JabRef.
* Fehlermeldungen bei fehlendem Audiogerät sowie bei fehlendem oder ungültigem API-Key, ohne Absturz.

## 3.2 Nicht zu testende Merkmale (Features / Funktionen)

| Merkmal | Begründung |
| ------- | ---------- |
| Bestehende JabRef-Klassen (`EntryEditorTab`, `BibEntry`, `PreferencesService`, `ThemeManager`) | Sie werden vom JabRef-Projekt selbst getestet und gelten als gegeben. Geprüft wird nur, ob die neuen Klassen korrekt mit ihnen zusammenarbeiten. |
| Klangqualität und Aussprache der Sprachausgabe | Sie hängen von der eingesetzten TTS-Bibliothek ab, die nicht von der Gruppe entwickelt wird, und sind subjektiv. Geprüft wird nur, dass der richtige Text vollständig ausgegeben wird. |
| Zeitliche Genauigkeit des Highlightings im Millisekundenbereich | Die Zeitpunkte der Wortgrenzen liefert die TTS-Bibliothek. Geprüft wird, dass die Markierung für das menschliche Auge synchron zur Sprache läuft, nicht der exakte Zeitversatz. |
| Interne Funktionsweise des Cloud-Anbieters | Die Cloud-API ist ein externer Dienst. Geprüft wird nur, dass `CloudVoiceEngine` Text korrekt übergibt und Fehler (fehlender oder ungültiger API-Key, keine Verbindung) richtig meldet. Wird die optionale Cloud-Sprachausgabe (O01) nicht umgesetzt, entfallen diese Tests. |
| Auto-Play beim Öffnen eines Eintrags | Optionale Funktion (O02). Sie wird nur getestet, falls sie umgesetzt wird. |
| Leistung und Last (z. B. Antwortzeiten, Speicherverbrauch) | Im Pflichtenheft sind keine Leistungsanforderungen festgelegt. Sehr lange Abstracts werden nur funktional geprüft (vollständig vorgelesen, keine Blockade der Oberfläche). |
| Zusammenspiel mit Screenreadern | Nicht Teil der Anforderungen. Die Accessibility Suite ersetzt keinen Screenreader. |
| Kombination des High-Contrast-Modus mit eigenen Themes der User | User-eigene CSS-Dateien sind nicht vorhersehbar. Getestet wird der High-Contrast-Modus mit den mitgelieferten Themes in den Farbschemata *Light* und *Dark*. |

# 4. Vorgehensweise

## 4.1 Modul- und Integrationstests

Modul- und Integrationstests werden mit JUnit 5 und Mockito geschrieben, den Test-Frameworks, die JabRef bereits verwendet. Die Testklassen liegen im Testverzeichnis des jeweiligen JabRef-Moduls, im selben Package wie die getestete Klasse, und heissen nach dem Muster `<Klasse>Test` (z. B. `TextFormatterTest`). Ausgeführt werden sie lokal mit `./gradlew test` vor jedem Merge in den Gruppen-Branch sowie automatisch in der CI des Forks, sofern diese eingerichtet ist.

Das Vorgehen pro Komponente:

* **`TextFormatter`:** Parametrisierte Tests mit vorbereiteten `BibEntry`-Objekten decken alle Kombinationen vorhandener und fehlender Felder, LaTeX in Feldwerten und das Jahr aus `date` ab. Da die Klasse keine Oberfläche hat, sind diese Tests vollständig automatisiert.
* **`VoiceEngineManager` und `VoiceEngine`:** Statt einer echten Sprachausgabe wird eine Test-Engine verwendet, die keinen Ton ausgibt und `onWordSpoken()` sowie das Ende der Wiedergabe gezielt auslöst. Damit werden die Zustandswechsel (IDLE, LOADING, PLAYING, PAUSED), das Stoppen einer laufenden Wiedergabe beim Start einer neuen und der Vorrang vor Tooltips geprüft. Fehler der `CloudVoiceEngine` werden mit einer simulierten Verbindung (Mockito) ausgelöst.
* **`AccessibilityPreferences`:** Speichern, Laden und Standardwerte werden mit einem simulierten `PreferencesService` geprüft.
* **`AccessibilityTab`:** Die Logik ohne Darstellung (Umrechnung von `wordIndex` in eine Textposition, Grenzen der Schriftgrösse, Aktivierung bzw. Deaktivierung von A+ und A−) wird in eigene Methoden ausgelagert und automatisiert getestet.
* **High-Contrast-Stylesheet:** Automatisiert wird geprüft, dass das Stylesheet beim Einschalten den Scenes hinzugefügt und beim Ausschalten wieder entfernt wird.

**Integrationstests** prüfen das Zusammenspiel mehrerer Klassen mit der Test-Engine, insbesondere den Ablauf aus dem Sequenzdiagramm: Klick auf Play, Meldung gesprochener Wörter, Markierung im Tab und Ende der Wiedergabe. Ebenso geprüft wird, dass ein Wechsel des Eintrags eine laufende Wiedergabe stoppt.

Nicht automatisiert getestet werden die tatsächliche Tonausgabe, echtes Mausverhalten bei Tooltips und die visuelle Wirkung der Farben. Diese Teile werden in den manuellen Funktionstests (Abschnitt 4.2) abgedeckt.

Gemäss Projektplan schreibt Mitglied C die Tests zu Satzbau und fehlenden Feldern (T22), Mitglied B die Tests der Wiedergabe (T23). Neue Tests werden zusammen mit dem Code eingecheckt, den sie prüfen.

## 4.2 Funktionstest

Die funktionalen Anforderungen werden manuell über die grafische Oberfläche von JabRef getestet. Grundlage sind die Abnahmekriterien /A10/ bis /A50/ und die Use-Cases aus dem Anhang des Pflichtenhefts. Jede Anforderung aus Abschnitt 3.1.1 wird durch mindestens einen Funktionstest (/TF../, siehe Abschnitt 6.2) abgedeckt.

Ablauf der Funktionstests:

1. JabRef wird aus dem aktuellen Stand des Gruppen-Branchs gebaut und mit der vorbereiteten Testbibliothek (Abschnitt 5) gestartet.
2. Die Testperson führt jeden Testfall Schritt für Schritt aus und vergleicht das Ergebnis mit der erwarteten Ausgabe.
3. Das Ergebnis wird in einem Testprotokoll festgehalten: Testfall, Datum, Testperson, Betriebssystem, Ergebnis (bestanden / nicht bestanden) und bei Fehlern eine kurze Beschreibung.
4. Gefundene Fehler werden als Issue im Repository erfasst und nach der Korrektur mit demselben Testfall erneut geprüft.

Damit die Tests unabhängig vom Entwickler sind, führt nach Möglichkeit ein anderes Gruppenmitglied die Funktionstests einer Komponente durch als dasjenige, das sie entwickelt hat.

Besondere Prüfungen:

* **Hintergrundbetrieb (/F90/):** Während einer laufenden Wiedergabe werden andere Funktionen von JabRef bedient (Eintrag wechseln, Menüs öffnen, Felder bearbeiten). Die Oberfläche muss ohne spürbare Verzögerung reagieren.
* **Highlighting (/F40/):** Die Testperson hört zu und liest mit. Geprüft wird, dass stets das gesprochene Wort markiert ist, auch bei mehrfach vorkommenden Wörtern.
* **High-Contrast (/F70/):** Zusätzlich zur Sichtprüfung des ganzen Hauptfensters werden die wichtigsten Text-/Hintergrund-Kombinationen mit einem Kontrast-Werkzeug gemessen (Ziel: mindestens 7:1), in beiden Farbschemata.
* **Fehlerfälle:** Getestet wird ohne Audiogerät und, falls umgesetzt, mit fehlendem bzw. ungültigem API-Key und ohne Internetverbindung.

Die Funktionstests der Oberfläche führt gemäss Projektplan Mitglied D durch (T24). Nach dem Zusammenführen aller Änderungen (T25) wiederholt das ganze Team alle Funktionstests als End-to-End-Abnahme (T26), gefolgt von einem Barrierefreiheitscheck und Regressionstests (T27).

# 5. Hardware und Softwareanforderungen

**Hardware**

* Ein Rechner, auf dem JabRef läuft (Windows, macOS oder Linux). Damit plattformabhängiges Verhalten der Sprachausgabe auffällt, werden die manuellen Tests auf mindestens zwei verschiedenen Betriebssystemen durchgeführt.
* Ein funktionierendes Audiogerät (Lautsprecher oder Kopfhörer) für alle manuellen Tests der Sprachausgabe und der Audio-Tooltips. Für den Fehlerfall „kein Audiogerät“ wird das Gerät zusätzlich deaktiviert bzw. getrennt.
* Eine Maus oder ein Touchpad, um Hover-Verhalten und Verweildauer der Audio-Tooltips realistisch zu prüfen.

**Software**

* Java Development Kit (JDK) 21 und der Gradle Wrapper des JabRef-Projekts, um JabRef zu bauen und die Tests auszuführen.
* Der Fork von JabRef mit dem Branch der Gruppe g04, inklusive der in JabRef bereits verwendeten Test-Frameworks JUnit 5 und Mockito für die automatisierten Tests.
* Eine Entwicklungsumgebung (z. B. IntelliJ IDEA) zum Ausführen und Debuggen einzelner Tests.
* Die im Projekt gewählte Offline-TTS-Bibliothek (Ergebnis von Arbeitspaket T02) bzw. die Sprachausgabe des Betriebssystems.
* Eine vorbereitete Testbibliothek (`.bib`-Datei) mit gezielt gewählten Einträgen: ein vollständiger Eintrag, Einträge ohne Titel, ohne Verlag, ohne Abstract und ohne Jahr, ein Eintrag mit Jahr nur im Feld `date`, Einträge mit LaTeX-Befehlen in den Feldern sowie ein Abstract mit mehrfach vorkommenden Wörtern für das Highlighting.
* Ein Werkzeug zur Prüfung des Kontrastverhältnisses (z. B. Colour Contrast Analyser oder WebAIM Contrast Checker), um im High-Contrast-Modus das Verhältnis von mindestens 7:1 nachzuweisen.
* Die High-Contrast-CSS-Datei der Gruppe g04. Vor dem Test ist zu prüfen, welche Farbvariablen der verwendete JabRef-Stand nutzt (`-color-*` ab JabRef 6, `-jr-*` in JabRef 5.x), da Variablen mit falschem Namen ohne Fehlermeldung ignoriert werden. Der High-Contrast-Modus wird mit beiden Farbschemata von JabRef (*Light* und *Dark*) getestet.

**Netzwerk und Accounts**

* Für die Basisfunktionen ist kein Internetzugang nötig. Die lokale Sprachausgabe wird bewusst auch ohne Netzwerkverbindung getestet, um die Offline-Fähigkeit nachzuweisen.
* Nur für die optionale Cloud-Sprachausgabe: Internetzugang, ein Account beim gewählten Cloud-Anbieter mit gültigem API-Key sowie ein absichtlich ungültiger API-Key, um die Fehlermeldung zu prüfen. Der gültige API-Key wird nicht ins Repository eingecheckt, sondern nur lokal in den Preferences hinterlegt.

# 6. Testfälle

## 6.1 Modultests

Die Modultests werden automatisiert mit JUnit 5 und Mockito ausgeführt (siehe Abschnitt 4.1). Für die Wiedergabe wird die Hilfsklasse `FakeVoiceEngine` verwendet: Sie gibt keinen Ton aus und löst `onWordSpoken()`, das Ende der Wiedergabe und Fehler gezielt aus.

| Name der Klasse | Name des Testfalls |
| --------------- | ------------------ |
| `TextFormatterTest` | `formatsCompleteEntry` |
| | `usesEntryTypeNameUnchanged` |
| | `omitsPublisherPartWhenPublisherMissing` |
| | `usesYearFromDateWhenYearMissing` |
| | `omitsYearPartWhenYearAndDateMissing` |
| | `usesWithoutTitleWhenTitleMissing` |
| | `appendsNoAbstractAvailableWhenAbstractMissing` |
| | `formatsEntryWithOnlyType` |
| | `convertsLatexCommandsToUnicode` |
| | `removesCurlyBraces` |
| | `sameFieldsProduceSameSentence` |
| `VoiceEngineManagerTest` | `speakChangesStateFromIdleToLoading` |
| | `firstSpokenWordChangesStateToPlaying` |
| | `pauseChangesStateToPaused` |
| | `resumeRestartsAtLastHighlightedWord` |
| | `finishedPlaybackReturnsToIdle` |
| | `stopFromPausedReturnsToIdle` |
| | `speakStopsRunningPlaybackFirst` |
| | `engineErrorReturnsToIdleAndReportsError` |
| | `usesLocalEngineByDefault` |
| | `usesEngineConfiguredInPreferences` |
| | `tooltipSpokenWhenIdle` |
| | `tooltipIgnoredWhilePlaying` |
| | `tooltipIgnoredWhilePaused` |
| | `volumeChangeAppliesToNextPlayback` |
| `CloudVoiceEngineTest` | `sendsExactTextToApi` |
| | `reportsErrorWhenApiKeyMissing` |
| | `reportsErrorWhenApiKeyInvalid` |
| | `reportsErrorWhenNoConnection` |
| | `doesNotFallBackToLocalEngine` |
| `AccessibilityPreferencesTest` | `returnsDefaultValuesOnFirstStart` |
| | `storesAndLoadsVolume` |
| | `storesAndLoadsAllSettings` |
| `AccessibilityTabTest` | `rebuildsSentenceWhenFieldChanges` |
| | `mapsWordIndexToCharacterRange` |
| | `mapsRepeatedWordToCorrectOccurrence` |
| | `ignoresWordIndexOutOfRange` |
| | `defaultFontSizeIs18pt` |
| | `increaseAndDecreaseChangeFontSizeByTwoPoints` |
| | `disablesIncreaseButtonAt36pt` |
| | `disablesDecreaseButtonAt12pt` |
| | `highContrastCheckboxSyncsWithPreferences` |
| `GlobalAudioTooltipManagerTest` | `ignoresEmptyTooltipText` |
| | `doesNotSpeakWhenTooltipsDisabled` |
| | `cancelsTimerOnMouseExit` |
| `HighContrastStylesheetTest` | `addsStylesheetToScenesWhenEnabled` |
| | `removesStylesheetWhenDisabled` |
| | `addsStylesheetOnlyOnce` |
| `AccessibilityPlaybackIntegrationTest` | `playbackHighlightsReportedWordsAndClearsAtEnd` |
| | `changingEntryStopsPlaybackAndShowsNewSentence` |
| | `tooltipDoesNotTriggerTabHighlight` |

Die folgenden Module lassen sich nicht sinnvoll automatisiert testen, weil sie echte Tonausgabe oder echtes Mausverhalten benötigen. Sie werden manuell geprüft.

##### Testfall: /TM10/
*Testziel:* `LocalVoiceEngine` gibt einen Text hörbar und vollständig aus und meldet die gesprochenen Wörter in der richtigen Reihenfolge.

*Voraussetzung:* JabRef ist aus dem Gruppen-Branch gebaut; ein Audiogerät ist angeschlossen; die lokale Sprachausgabe ist in den Preferences gewählt.

*Eingabe:* Über einen Test-Einstiegspunkt (z. B. eine kleine Main-Methode) wird `playText("one two three two one")` mit einem Callback aufgerufen, der jedes gemeldete Wort mit `wordIndex` in die Konsole schreibt.

*Erwartete Ausgabe:* Alle fünf Wörter sind hörbar. Die Konsole zeigt die Indizes 0 bis 4 in aufsteigender Reihenfolge mit den passenden Wörtern, jeweils ungefähr zum Zeitpunkt, an dem das Wort gesprochen wird.

*Abhängigkeiten:* Eingesetzte Offline-TTS-Bibliothek (Arbeitspaket T02).

##### Testfall: /TM20/
*Testziel:* `LocalVoiceEngine` funktioniert ohne Internetverbindung.

*Voraussetzung:* Wie /TM10/; zusätzlich ist die Netzwerkverbindung des Rechners getrennt.

*Eingabe:* Wie /TM10/.

*Erwartete Ausgabe:* Wie /TM10/; es erscheint keine Fehlermeldung.

*Abhängigkeiten:* /TM10/.

##### Testfall: /TM30/
*Testziel:* `GlobalAudioTooltipManager` reagiert mit echter Maus korrekt auf Verweilen, Verlassen und schnellen Wechsel zwischen Elementen.

*Voraussetzung:* JabRef läuft; Audio-Tooltips sind in den Preferences aktiviert; im Accessibility-Tab läuft keine Wiedergabe.

*Eingabe:*
1. Maus etwa 1 Sekunde auf einem Toolbar-Button stehen lassen.
2. Maus kürzer als eine halbe Sekunde über einen Button bewegen und weiterziehen.
3. Maus auf einem Button stehen lassen und während des Vorlesens wegbewegen.
4. Maus zügig über mehrere Buttons nacheinander ziehen und auf dem letzten stehen lassen.

*Erwartete Ausgabe:*
1. Der Tooltip-Text wird vorgelesen.
2. Es wird nichts vorgelesen.
3. Das Vorlesen bricht sofort ab.
4. Nur der Tooltip des letzten Buttons wird vorgelesen; es überlagern sich keine Ausgaben.

*Abhängigkeiten:* /TM10/.

## 6.2 Funktionstests

Alle Funktionstests werden manuell über die Oberfläche von JabRef durchgeführt (siehe Abschnitt 4.2). Sie verwenden die Testbibliothek `testplan.bib` mit den folgenden Einträgen:

| Citation Key | Inhalt |
| ------------ | ------ |
| `complete` | Typ `book`, Titel „Design Patterns“, Verlag „Addison-Wesley“, Jahr 1994, kurzer Abstract |
| `noAbstract` | Wie `complete`, aber ohne Abstract |
| `noPublisher` | Typ `article`, Titel, Jahr und Abstract, aber ohne Verlag |
| `noTitle` | Typ `misc`, Verlag, Jahr und Abstract, aber ohne Titel |
| `onlyType` | Typ `misc`, sonst keine der verwendeten Felder |
| `dateOnly` | Vollständiger Eintrag, Jahr nur im Feld `date` (z. B. `2015-05-28`), Feld `year` leer |
| `latex` | Titel und Abstract mit LaTeX, z. B. `{M\"{u}ller}` und `{\'e}tude` |
| `repeatedWords` | Abstract mit mehrfach vorkommenden Wörtern, z. B. „the model learns the model of the data“ |
| `longAbstract` | Abstract mit mindestens 300 Wörtern |

##### Testfall: /TF10/
*Testziel:* Der Tab „Accessibility“ ist im Entry Editor vorhanden (/F10/, /A10/).

*Voraussetzung:* JabRef läuft mit geöffneter `testplan.bib`.

*Eingabe:* Eintrag `complete` auswählen.

*Erwartete Ausgabe:* Im Entry Editor erscheint neben den bestehenden Tabs (z. B. *Required fields*, *Comments*) der Tab „Accessibility“. Ein Klick darauf öffnet ihn ohne Fehlermeldung.

*Abhängigkeiten:* Keine.

##### Testfall: /TF20/
*Testziel:* Für einen vollständigen Eintrag wird der korrekte Satz angezeigt (/F20/, /A10/).

*Voraussetzung:* /TF10/ bestanden.

*Eingabe:* Eintrag `complete` auswählen und Tab „Accessibility“ öffnen.

*Erwartete Ausgabe:* Der Tab zeigt in grosser Schrift: „This book titled Design Patterns published by Addison-Wesley in 1994. The abstract: [Abstract von 'complete']“.

*Abhängigkeiten:* /TF10/.

##### Testfall: /TF21/
*Testziel:* Bei fehlenden Feldern bleibt der Satz sinnvoll und fehlerfrei (/F21/, /A10/).

*Voraussetzung:* /TF20/ bestanden.

*Eingabe:* Nacheinander die Einträge `noAbstract`, `noPublisher`, `noTitle` und `onlyType` auswählen.

*Erwartete Ausgabe:*
* `noAbstract`: Der Satz endet nach dem Jahr mit „No abstract available.“
* `noPublisher`: Der Teil „published by“ fehlt vollständig, z. B. „This article titled [Titel] in [Jahr]. The abstract: …“.
* `noTitle`: Der Satz beginnt mit „This misc without title“.
* `onlyType`: „This misc without title. No abstract available.“

In keinem Fall erscheinen leere Platzhalter, doppelte Leerzeichen oder eine Fehlermeldung.

*Abhängigkeiten:* /TF20/.

##### Testfall: /TF22/
*Testziel:* Feldwerte werden bereinigt, und das Jahr wird aus `date` übernommen (Logik 5.3 A).

*Voraussetzung:* /TF20/ bestanden.

*Eingabe:* Nacheinander die Einträge `latex` und `dateOnly` auswählen.

*Erwartete Ausgabe:* Bei `latex` zeigt der Satz „Müller“ und „étude“ ohne Backslashes oder geschweifte Klammern. Bei `dateOnly` steht „in 2015“ im Satz.

*Abhängigkeiten:* /TF20/.

##### Testfall: /TF23/
*Testziel:* Der Satz wird aktualisiert, wenn ein Feld geändert wird (Logik 5.3 A).

*Voraussetzung:* Eintrag `complete` ist ausgewählt, Tab „Accessibility“ ist offen.

*Eingabe:* Im Tab *Required fields* das Jahr auf 1995 ändern und zurück zum Tab „Accessibility“ wechseln.

*Erwartete Ausgabe:* Der Satz enthält „in 1995“.

*Abhängigkeiten:* /TF20/.

##### Testfall: /TF30/
*Testziel:* Vorlesen lässt sich starten, pausieren und fortsetzen (/F30/, /A20/).

*Voraussetzung:* Eintrag `complete` ist ausgewählt, Tab „Accessibility“ ist offen, Audiogerät angeschlossen.

*Eingabe:*
1. Lautsprecher-Button klicken.
2. Nach einigen Wörtern erneut klicken.
3. Erneut klicken.

*Erwartete Ausgabe:*
1. Der Satz wird vorgelesen; der Button zeigt das Pause-Symbol.
2. Die Wiedergabe pausiert; das zuletzt markierte Wort bleibt markiert; der Button zeigt das Play-Symbol.
3. Die Wiedergabe setzt am Anfang des markierten Wortes fort und läuft bis zum Ende. Danach verschwindet die Markierung und der Button zeigt wieder das Play-Symbol.

*Abhängigkeiten:* /TF20/, /TM10/.

##### Testfall: /TF31/
*Testziel:* Ein Wechsel des Eintrags stoppt die Wiedergabe (Logik 5.3 B).

*Voraussetzung:* Wie /TF30/.

*Eingabe:*
1. Wiedergabe von `complete` starten und während des Vorlesens den Eintrag `noAbstract` auswählen.
2. Wiedergabe von `noAbstract` starten, pausieren und dann `complete` auswählen; anschliessend den Lautsprecher-Button klicken.

*Erwartete Ausgabe:*
1. Die Wiedergabe stoppt sofort; der Tab zeigt den Satz von `noAbstract` ohne Markierung.
2. Die Wiedergabe beginnt am Anfang des Satzes von `complete`, nicht an der alten Pausenposition.

*Abhängigkeiten:* /TF30/.

##### Testfall: /TF40/
*Testziel:* Das gesprochene Wort wird synchron hervorgehoben, auch bei mehrfach vorkommenden Wörtern (/F40/, /A20/).

*Voraussetzung:* Eintrag `repeatedWords` ist ausgewählt, Tab „Accessibility“ ist offen.

*Eingabe:* Wiedergabe starten, zuhören und mitlesen.

*Erwartete Ausgabe:* Zu jedem Zeitpunkt ist genau ein Wort markiert, und zwar das gerade gesprochene. Beim zweiten „model“ ist das zweite Vorkommen markiert, nicht das erste. Am Ende ist keine Markierung mehr sichtbar.

*Abhängigkeiten:* /TF30/.

##### Testfall: /TF50/
*Testziel:* Die Schriftgrösse lässt sich anpassen und respektiert die Grenzen (/F50/, /A30/).

*Voraussetzung:* Eintrag `complete` ist ausgewählt, Tab „Accessibility“ ist offen, Schriftgrösse auf Standard (18 pt).

*Eingabe:*
1. Einmal A+ klicken, dann einmal A− klicken.
2. A+ so oft klicken, bis der Button deaktiviert ist.
3. A− so oft klicken, bis der Button deaktiviert ist.
4. Während einer laufenden Wiedergabe A+ klicken.

*Erwartete Ausgabe:*
1. Der Text wird grösser, danach wieder auf die Ausgangsgrösse verkleinert.
2. A+ ist bei 36 pt deaktiviert.
3. A− ist bei 12 pt deaktiviert.
4. Die Schrift wird grösser; die Wiedergabe und die Markierung laufen ohne Unterbrechung weiter.

*Abhängigkeiten:* /TF20/.

##### Testfall: /TF60/
*Testziel:* Tooltips werden beim Verweilen vorgelesen und beim Verlassen abgebrochen (/F60/, /A40/).

*Voraussetzung:* Audio-Tooltips sind in den Preferences aktiviert; keine Wiedergabe im Tab.

*Eingabe:*
1. Maus auf dem Toolbar-Icon „Neuer Eintrag“ stehen lassen.
2. Maus während des Vorlesens wegbewegen.

*Erwartete Ausgabe:*
1. Nach kurzer Verweildauer wird der Tooltip-Text des Icons vorgelesen.
2. Das Vorlesen stoppt sofort.

*Abhängigkeiten:* /TM30/.

##### Testfall: /TF61/
*Testziel:* Tooltips werden nicht vorgelesen, wenn sie deaktiviert sind oder der Tab gerade vorliest (/F60/, /F80/, Logik 5.3 B).

*Voraussetzung:* Wie /TF60/.

*Eingabe:*
1. Wiedergabe im Tab „Accessibility“ starten und die Maus auf einem Toolbar-Icon stehen lassen.
2. Wiedergabe pausieren und die Maus erneut auf dem Icon stehen lassen.
3. Wiedergabe stoppen, Audio-Tooltips in den Preferences deaktivieren und die Maus auf dem Icon stehen lassen.

*Erwartete Ausgabe:* In allen drei Fällen wird kein Tooltip vorgelesen. In Fall 1 läuft die Wiedergabe im Tab ungestört weiter, und es entsteht keine Markierung durch den Tooltip.

*Abhängigkeiten:* /TF30/, /TF60/.

##### Testfall: /TF70/
*Testziel:* Der High-Contrast-Modus färbt das ganze Hauptfenster kontrastreich (/F70/, /A50/).

*Voraussetzung:* JabRef läuft mit Farbschema *Light*; der Eintrag `complete` ist ausgewählt, der Tab „Accessibility“ ist offen.

*Eingabe:*
1. Checkbox „High-Contrast“ im Tab aktivieren.
2. Mit dem Kontrast-Werkzeug folgende Stellen messen: Text im Tab, markiertes Wort während der Wiedergabe, Eintragstabelle (normale und ausgewählte Zeile), Menüleiste, Toolbar-Icons, Links, angekreuzte Checkbox, Tooltip.
3. Checkbox wieder deaktivieren.
4. Schritte 1 bis 3 mit Farbschema *Dark* wiederholen.

*Erwartete Ausgabe:*
1. Das gesamte Hauptfenster wechselt sofort auf die kontrastreichen Farben, nicht nur der Tab.
2. Jede gemessene Text-/Hintergrund-Kombination erreicht mindestens 7:1. Das markierte Wort ist zusätzlich unterstrichen. Häkchen in Checkboxen bleiben sichtbar.
3. Das ursprüngliche Farbschema ist wiederhergestellt.
4. Wie 1 bis 3, auch im Farbschema *Dark*.

*Abhängigkeiten:* High-Contrast-Stylesheet, Kontrast-Werkzeug (Abschnitt 5).

##### Testfall: /TF80/
*Testziel:* Die Einstellungen für Audio-Tooltips, Sprechgeschwindigkeit und Lautstärke wirken wie erwartet (/F80/, /A40/).

*Voraussetzung:* Eintrag `complete` ist ausgewählt.

*Eingabe:*
1. Unter *Options → Preferences → Accessibility* die Sprechgeschwindigkeit erhöhen und die Lautstärke mit dem Schieberegler deutlich verringern; speichern.
2. Wiedergabe im Tab starten.
3. Während der Wiedergabe die Lautstärke wieder erhöhen und speichern.

*Erwartete Ausgabe:*
1. Der Schieberegler lässt nur Werte von 0 bis 100 % zu.
2. Der Satz wird schneller und leiser vorgelesen als vorher.
3. Die laufende Wiedergabe behält die alte Lautstärke; erst die nächste gestartete Wiedergabe ist lauter.

*Abhängigkeiten:* /TF30/.

##### Testfall: /TF81/
*Testziel:* Alle Einstellungen bleiben über einen Neustart erhalten (Logik 5.3 E).

*Voraussetzung:* Alle Accessibility-Einstellungen sind auf Werte geändert, die vom Standard abweichen (Lautstärke, Sprechgeschwindigkeit, Audio-Tooltips, High-Contrast).

*Eingabe:* JabRef schliessen und neu starten.

*Erwartete Ausgabe:* In den Preferences stehen dieselben Werte wie vor dem Neustart; der High-Contrast-Modus ist weiterhin aktiv.

*Abhängigkeiten:* /TF70/, /TF80/.

##### Testfall: /TF90/
*Testziel:* Die Wiedergabe blockiert die Bedienung von JabRef nicht (/F90/).

*Voraussetzung:* Eintrag `longAbstract` ist ausgewählt, Tab „Accessibility“ ist offen.

*Eingabe:* Wiedergabe starten und währenddessen in der Eintragstabelle scrollen, ein Menü öffnen und schliessen sowie im Tab *Required fields* eines anderen Eintrags ein Feld bearbeiten.

*Erwartete Ausgabe:* Alle Aktionen reagieren ohne spürbare Verzögerung, und die Oberfläche friert nicht ein. Beim Bearbeiten des anderen Eintrags stoppt die Wiedergabe gemäss /TF31/.

*Abhängigkeiten:* /TF30/, /TF31/.

##### Testfall: /TF91/
*Testziel:* Ohne Audiogerät zeigt JabRef eine Fehlermeldung und stürzt nicht ab (Logik 5.3 E).

*Voraussetzung:* Alle Audiogeräte sind deaktiviert bzw. getrennt; Eintrag `complete` ist ausgewählt.

*Eingabe:* Lautsprecher-Button klicken.

*Erwartete Ausgabe:* Es erscheint eine verständliche Fehlermeldung. Der Button kehrt in den Ausgangszustand zurück, und JabRef bleibt bedienbar.

*Abhängigkeiten:* /TF30/.

##### Testfall: /TF92/
*Testziel:* Fehler der Cloud-Sprachausgabe werden gemeldet, ohne auf die lokale Sprachausgabe auszuweichen (Logik 5.3 E). Nur durchzuführen, falls die optionale Cloud-Sprachausgabe (O01) umgesetzt ist.

*Voraussetzung:* In den Preferences ist die Cloud-Sprachausgabe gewählt; Eintrag `complete` ist ausgewählt.

*Eingabe:*
1. API-Key leer lassen und den Lautsprecher-Button klicken.
2. Einen absichtlich ungültigen API-Key eintragen und den Button klicken.
3. Gültigen API-Key eintragen, die Internetverbindung trennen und den Button klicken.
4. Internetverbindung wiederherstellen und den Button klicken.

*Erwartete Ausgabe:*
1. Fehlermeldung, dass der API-Key fehlt oder ungültig ist; es wird nichts vorgelesen.
2. Dieselbe Fehlermeldung; es wird nichts vorgelesen.
3. Fehlermeldung, dass keine Verbindung zum Cloud-Dienst besteht; es wird nichts vorgelesen.
4. Der Satz wird über die Cloud-Sprachausgabe vorgelesen.

In den Fällen 1 bis 3 kehrt der Button jeweils in den Ausgangszustand zurück.

*Abhängigkeiten:* Account beim Cloud-Anbieter mit gültigem API-Key (Abschnitt 5).
