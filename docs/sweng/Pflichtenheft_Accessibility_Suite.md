# Pflichtenheft: Accessibility Suite

**Gruppe g04**
Universität Basel – Software Engineering (HS 2026)

---

## 1 Einleitung

### 1.1 Zweck

Dieses Dokument dient als Spezifikation (Pflichtenheft) für die geplante Erweiterung „Accessibility Suite" in JabRef. Es beschreibt die Anforderungen sowie die Abnahmekriterien für die Implementierung im Rahmen des Kurses Software Engineering.

### 1.2 Einsatzbereich und Ziele

Die Modifikationen richten sich an JabRef-User, welche die Literaturangaben barrierefrei nutzen möchten – insbesondere Personen mit Sehschwäche, Leseschwierigkeiten oder User, die sich lange Abstracts lieber vorlesen lassen.

**Neue Funktionen:**

- Neuer Tab „Accessibility" im Entry Editor mit automatisch zusammengestelltem Satz
- Vorlese-Funktion (Text-to-Speech) mit Live-Highlighting des gesprochenen Textes
- Buttons zum Vergrössern und Verkleinern der Schrift (A+ / A−)
- Vorlesen von Tooltips beim Überfahren mit der Maus
- High-Contrast-Modus für bessere Lesbarkeit

**Mögliche weitere Funktionen:**

- Auswahl zwischen lokaler Sprachausgabe und externer Cloud-API (mit API-Key)
- Option zum automatischen Abspielen beim Öffnen eines Eintrags

### 1.3 Definitionen

| Begriff | Bedeutung |
|---|---|
| Accessibility Tab | Neuer Reiter im Entry Editor, welcher den formatierten Vorlesetext anzeigt. |
| TTS | Text-to-Speech (Sprachausgabe des Textes über die Lautsprecher). |
| Eintrags-Satz | Der aus den Feldern erzeugte Satz (z. B. „This book titled 'Design Patterns' published by Gamma in 1994. The abstract: ..."). |
| Highlighting | Farbliches Markieren des Wortes, welches gerade vorgelesen wird. |
| Audio-Tooltip | Vorlesen des Hilfetextes, wenn die Maus über einem Button verweilt. |
| High-Contrast | Farbschema mit hohem Kontrast (z. B. Schwarz/Gelb) für Sehbehinderte. |

### 1.4 Referenzierte Dokumente

- JabRef Dokumentation: <https://docs.jabref.org/>

### 1.5 Überblick

In den Abschnitten 2.1, 2.2 und 3 werden die zu implementierenden Erweiterungen detaillierter beschrieben. In den Abschnitten 2.3 und 2.4 werden zudem die Rahmenbedingungen sowie die erwarteten Benutzer beschrieben. Im Anhang sind einige typische Anwendungsfälle zu finden.

---

## 2 Allgemeine Beschreibung

### 2.1 Einbettung

Wird ein Eintrag in JabRef ausgewählt, öffnet sich unten der Entry Editor. Dort wird neben Reitern wie *Required fields* oder *Comments* neu der Tab „Accessibility" eingebettet.

Zusätzlich werden in den JabRef-Einstellungen unter *Options → Preferences → Accessibility* Optionen zur Lautstärke, Sprechgeschwindigkeit und zur Aktivierung der Audio-Tooltips ergänzt.

### 2.2 Funktionen

Die **erste Erweiterung** ist der Accessibility-Tab. Anstatt den Abstract einfach nur roh anzuzeigen, baut JabRef aus den Daten des Eintrags einen zusammenhängenden englischen Satz zusammen (Typ, Titel, Autor, Jahr und Abstract). Dieser Text wird gross angezeigt. Im Tab befinden sich ein Lautsprecher-Button zum Starten/Stoppen der Sprachausgabe sowie zwei Buttons (A+ und A−), mit denen der Text vergrössert oder verkleinert werden kann. Während des Vorlesens wird der Text synchron hervorgehoben.

Die **zweite Erweiterung** sind Audio-Tooltips. Wenn der User mit der Maus über Icons oder Buttons fährt, wird der Hinweistext laut vorgelesen.

Die **dritte Erweiterung** ist ein High-Contrast-Modus, der über die Einstellungen oder ein Icon aktiviert werden kann, um die Lesbarkeit des Interfaces stark zu erhöhen.

### 2.3 Benutzerprofile

JabRef-User sind in der Regel Forschende und Studierende:

- **Sehbehinderte oder leseschwache User:** Können kleine Schrift schwer lesen und profitieren davon, wenn der Inhalt als ganzer Satz vorgelesen und gross dargestellt wird.
- **Durchschnittliche User:** Möchten vielleicht nebenbei beim Durchscrollen von Papern den Abstract kurz anhören, ohne alles selbst lesen zu müssen.

### 2.4 Einschränkungen, Annahmen und Abhängigkeiten

Als Ausgangslage wird die aktuelle JabRef-Version auf Basis von Java 21 verwendet. Die Entwicklung findet mit JavaFX statt. Für die Tonausgabe wird ein funktionierendes Audiogerät (Lautsprecher/Kopfhörer) vorausgesetzt. Die Basisfunktionen müssen offline funktionieren.

---

## 3 Einzelanforderungen

| ID | Anforderung |
|---|---|
| /F10/ | Im Entry Editor von JabRef muss ein zusätzlicher Tab mit der Bezeichnung „Accessibility" neben den bestehenden Tabs integriert werden. |
| /F20/ | Im Tab muss automatisch ein englischer Satz aus den Feldern des Eintrags angezeigt werden nach dem Muster: „This [Typ] titled [Titel] published by [Verlag] in [Jahr]. The abstract: [Abstract]". |
| /F21/ | Fehlen einzelne Felder (z. B. kein Abstract oder kein Verlag vorhanden), muss der Satz trotzdem sinnvoll und ohne Fehler angezeigt werden. |
| /F30/ | Im Tab muss ein Lautsprecher-/Kopfhörer-Button eingebettet werden, mit dem das Vorlesen gestartet und pausiert werden kann. |
| /F40/ | Während des Vorlesens muss das aktuell gesprochene Wort im Textfeld farblich hervorgehoben werden. |
| /F50/ | Im Tab müssen zwei Buttons (A+ und A−) eingebettet werden, mit denen die Schriftgrösse im Lesefenster angepasst werden kann. |
| /F60/ | Beim Verweilen mit der Maus auf einem Button oder Icon soll der Tooltip-Text laut vorgelesen werden (Audio-Tooltip). Damit gemeint ist alles innerhalb von Jabrefs Hauptfenster. |
| /F70/ | Das System muss einen umschaltbaren High-Contrast-Modus für das UI anbieten. |
| /F80/ | Unter Preferences muss eingestellt werden können, ob Audio-Tooltips aktiv sind und wie schnell gesprochen werden soll. Die Lautstärke kann eingestellt werden|
| /F90/ | Die Audiowiedergabe darf die normale Bedienung von JabRef nicht blockieren (muss im Hintergrund laufen). |

---

## 4 Abnahmekriterien

| ID | Kriterium |
|---|---|
| /A10/ | Nach Auswahl eines Eintrags und Klick auf den Tab „Accessibility" wird der generierte Satz mit den korrekten Daten angezeigt. |
| /A20/ | Klick auf den Lautsprecher-Button startet das Vorlesen; das gesprochene Wort wird synchron markiert. |
| /A30/ | Klick auf A+ vergrössert den Text im Tab, Klick auf A− verkleinert ihn. |
| /A40/ | Wenn in den Preferences aktiviert, liest das System den Tooltip eines Buttons vor, sobald die Maus darauf stehen bleibt. |
| /A50/ | Das Umschalten auf High-Contrast ändert die Farben im Tab auf kontrastreiche Farben. |

---

## Anhang A: Use-Cases

### Use Case 1: Eintragszusammenfassung vorlesen

- **Name:** Abstract vorlesen
- **Akteure:** Otto Normal (O.N.)
- **Vorbedingungen:** O.N. hat eine Literaturliste in JabRef geöffnet und einen Eintrag mit Abstract ausgewählt.
- **Standardablauf:**
    1. O.N. klickt im Entry Editor auf den Tab „Accessibility".
    2. O.N. sieht den generierten Satz (Titel, Autoren, Abstract).
    3. O.N. klickt auf den Lautsprecher-Button.
    4. Das System beginnt den Text vorzulesen und hebt die Wörter synchron hervor.
    5. O.N. klickt auf A+, weil ihm der Text zu klein ist. Die Schrift wird grösser.
    6. Die Sprachausgabe stoppt am Ende des Textes.
- **Nachbedingungen Erfolg:** O.N. hat die Zusammenfassung gehört und konnte mitlesen.
- **Nachbedingung Sonderfall 1a:** O.N. klickt während des Lesens nochmals auf den Button. Die Wiedergabe pausiert.
- **Nachbedingung Sonderfall 1b:** Der Eintrag hat keinen Abstract. Der Satz endet nach dem Erscheinungsjahr mit dem Hinweis „No abstract available".

### Use Case 2: Icon via Audio-Tooltip erkunden

- **Name:** Tooltip anhören
- **Akteure:** Ben Sehbehindert (B.S.)
- **Vorbedingungen:** B.S. hat in den Einstellungen „Audio-Tooltips" aktiviert.
- **Standardablauf:**
    1. B.S. bewegt die Maus über das Icon „Neuer Eintrag" in der Toolbar.
    2. Die Maus bleibt kurz auf dem Icon stehen.
    3. Das System liest den Hilfetext „Neuer BibTeX-Eintrag" laut vor.
    4. B.S. bewegt die Maus weg; das Vorlesen stoppt.
- **Nachbedingungen Erfolg:** B.S. weiss, was das Icon macht, ohne das kleine Bild genau erkennen zu müssen.****
