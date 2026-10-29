# Logik des Systems

Die folgenden Einschränkungen gelten zusätzlich zu den Diagrammen. Sie legen fest, was das System in Grenz- und Konfliktfällen tun muss.

## 1. Bildung des Eintrags-Satzes

- `TextFormatter.formatAccessibilityText()` bildet den Satz ausschliesslich aus dem aktuell ausgewählten `BibEntry`. Gleiche Felder ergeben immer denselben Satz.
- Feldwerte werden vor dem Einsetzen bereinigt: LaTeX-Befehle und geschweifte Klammern werden entfernt bzw. in Unicode umgewandelt (`{\"o}` → „ö“), damit die Sprachausgabe keine Steuerzeichen vorliest.
- Der Eintragstyp wird unverändert als Typname eingesetzt (z. B. „article“, „book“, „inproceedings“). Eine Übersetzung ist nicht nötig, da die Sprachausgabe diese Namen ausreichend gut ausspricht.
- Das Jahr stammt aus dem Feld `year`; fehlt es, wird das Jahr aus `date` verwendet.
- Jeder Satzteil ist optional. Fehlt ein Feld, entfällt der ganze zugehörige Satzteil inklusive Präposition (kein „published by in 1994“). Fehlt der Titel, lautet der Satzanfang „This [Typ] without title“. Fehlt der Abstract, endet der Text mit „No abstract available.“
- Der Satz wird in `bindToEntry()` neu gebildet, sobald ein anderer Eintrag ausgewählt wird oder sich ein Feld des angezeigten Eintrags ändert.

## 2. Wiedergabe und Highlighting

- Es gibt pro JabRef-Instanz genau eine aktive Sprachausgabe: `VoiceEngineManager` ist ein Singleton und hält genau eine `activeEngine`. Startet eine neue Wiedergabe, wird eine laufende zuerst gestoppt.
- Die Vorlese-Wiedergabe im `AccessibilityTab` hat Vorrang vor Audio-Tooltips. Solange der Tab vorliest oder pausiert ist, liest `GlobalAudioTooltipManager` keine Tooltips vor.
- `VoiceEngine.playText()` läuft auf einem Hintergrund-Thread und darf den JavaFX-Thread nie blockieren. `onWordSpoken()` wird aus diesem Thread aufgerufen. Änderungen an der Oberfläche (Markierung in `textArea`, Symbol von `btnPlayPause`) erfolgen deshalb ausschliesslich über `Platform.runLater`.
- Gesprochen wird genau der Text in `textArea`. Der `wordIndex` in `onWordSpoken()` bezieht sich auf die Wörter dieses Textes, getrennt an Leerzeichen. Der Tab rechnet den Index in eine Zeichenposition um, damit auch mehrfach vorkommende Wörter korrekt markiert werden. Ein Index ausserhalb des Textes wird ignoriert, statt einen Fehler auszulösen.
- Es ist höchstens ein Wort gleichzeitig hervorgehoben. Am Textende oder beim Stoppen wird die Markierung entfernt; beim Pausieren bleibt sie stehen.
- Nur der `AccessibilityTab` ist als `VoiceReadingCallback` registriert. Beim Vorlesen eines Tooltips wird kein Highlighting im Tab ausgelöst.
- Ein Klick auf `btnPlayPause` während der Wiedergabe ruft `pause()` auf. Ein erneuter Klick setzt am Anfang des zuletzt markierten Wortes fort. Wurde der Eintrag während der Pause gewechselt oder geändert, ist die Pausenposition ungültig und die Wiedergabe beginnt von vorne.
- Ist `autoPlay` aktiv, startet die Wiedergabe beim Öffnen des Tabs automatisch. Sonst startet sie nur per Klick.
- Eine Änderung der Lautstärke wirkt erst ab der nächsten gestarteten Wiedergabe.

## 3. Audio-Tooltips

- Ein Tooltip wird nur vorgelesen, wenn `playTooltips` aktiv ist, der Tooltip-Text nicht leer ist und die Maus mindestens 500 ms auf dem Element verweilt (`hoverTimer`).
- Verlässt die Maus das Element, wird `hoverTimer` abgebrochen und ein laufendes Vorlesen sofort gestoppt. Derselbe Tooltip wird erst wieder vorgelesen, nachdem die Maus das Element verlassen und erneut betreten hat.
- Wechselt die Maus direkt auf ein anderes Element, wird der alte Tooltip abgebrochen, bevor der neue beginnt.
- `GlobalAudioTooltipManager.initialize()` wird genau einmal beim Start von JabRef auf der Haupt-Scene aufgerufen.

## 4. Darstellung

- Die Schriftgrösse in `textArea` liegt zwischen 12 und 36 pt, Standard 18 pt, Schrittweite 2 pt. An der Unter- bzw. Obergrenze ist der entsprechende Button (A− bzw. A+) deaktiviert.
- Der Zustand von `toggleHighContrast` und `highContrastEnabled` in `AccessibilityPreferences` stimmen immer überein. Eine Änderung an einer Stelle wird sofort an der anderen übernommen.
- Im High-Contrast-Modus erreichen alle Text-/Hintergrund-Kombinationen ein Kontrastverhältnis von mindestens 7:1 (WCAG AAA).
- Die Highlight-Farbe muss in beiden Modi vom normalen Text unterscheidbar sein. Im High-Contrast-Modus wird das Wort zusätzlich unterstrichen, damit die Markierung nicht nur über Farbe erkennbar ist.

## 5. Einstellungen und Fehlerfälle

- Die Lautstärke wird in den Preferences über einen Schieberegler von 0 bis 100 % eingestellt (Standard 80 %). Dadurch können keine ungültigen Werte eingegeben werden.
- Alle Werte in `AccessibilityPreferences` bleiben über einen Neustart von JabRef erhalten.
- `engineType` bestimmt, ob `LocalVoiceEngine` oder `CloudVoiceEngine` verwendet wird. Standard ist die lokale Engine, damit die Basisfunktionen offline funktionieren.
- Ist `CloudVoiceEngine` gewählt, aber `apiKey` leer oder ungültig oder keine Verbindung vorhanden, zeigt JabRef eine Fehlermeldung mit der Ursache (z. B. „API-Key fehlt oder ist ungültig“ bzw. „Keine Verbindung zum Cloud-Dienst“). Es erfolgt kein automatischer Wechsel auf `LocalVoiceEngine`, damit der User erkennt, dass die Cloud-Einstellungen geprüft werden müssen; `btnPlayPause` kehrt in den Ausgangszustand zurück.
- Ist kein Audiogerät verfügbar oder schlägt die Sprachausgabe fehl, zeigt JabRef eine Fehlermeldung. `btnPlayPause` kehrt in den Ausgangszustand zurück, und JabRef darf dabei nicht abstürzen.