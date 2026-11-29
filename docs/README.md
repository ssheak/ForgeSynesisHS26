# ForgeSynesis

### Software Engineering (HS26)
### Mitglieder

- Jasra Mohamed Yoosuf
- Erind Shima
- Shahriar Sheak
- Bavan Sivaloganathan 

## Projekt Beschreibung 
Forge Synesis ist eine Erweiterung für JabRef, die wissenschaftliche Literatur mit aktivem Lernen verbindet. Sie ermöglicht es, Inhalte aus wissenschaftlichen Publikationen und bibliografischen Einträgen in strukturierte Lernkarten umzuwandeln. Dadurch können wichtige Informationen direkt innerhalb des bestehenden Literaturverwaltungs-Workflows wiederholt und gefestigt werden.

Die Erweiterung nutzt die Gemini API, um ausgewählte wissenschaftliche Dokumente zu analysieren und relevante Konzepte, Definitionen, Fakten sowie zentrale Erkenntnisse zu identifizieren. Auf dieser Grundlage werden automatisch prägnante Frage-Antwort-Lernkarten erstellt. Dies reduziert den manuellen Aufwand bei der Erstellung von Lernmaterialien und erleichtert die Aufbereitung wissenschaftlicher Inhalte.

Das Ziel von Forge Synesis ist es, die Wissensextraktion aus wissenschaftlicher Literatur effizienter und zugänglicher zu gestalten. Durch die Integration in JabRef können Nutzer nahtlos vom Suchen und Organisieren wissenschaftlicher Literatur zum Verstehen und Wiederholen ihrer Inhalte übergehen, ohne zwischen verschiedenen Anwendungen wechseln zu müssen.

Hauptfunktionen
- Automatische Lernkartenerstellung: Generierung von Lernkarten aus ausgewählten wissenschaftlichen Dokumenten.

- KI-gestützte Inhaltsanalyse: Identifikation wichtiger Konzepte, Definitionen, Fakten und Informationen mithilfe der Gemini API.

- Frage-Antwort-Format: Automatische Umwandlung relevanter Inhalte in prägnante Frage-Antwort-Lernkarten.

- Integration in JabRef: Direkte Einbindung der Lernkartenerstellung in den bestehenden JabRef-Workflow.

- Zeitersparnis: Reduzierung des manuellen Aufwands bei der Erstellung von Lernmaterialien.

- Aktives Lernen: Unterstützung des aktiven Abrufs von Wissen (Active Recall) und der wiederholten Überprüfung erlernter Inhalte.

Forge Synesis soll den eigenen Lernprozess ergänzen und nicht ersetzen. Die KI unterstützt bei der Erstellung der Lernmaterialien, während die Nutzer weiterhin selbst für das Wiederholen, Verstehen und Überprüfen der generierten Inhalte verantwortlich sind.



# Forge Synesis öffnen

Forge Synesis kann derzeit direkt über eine Tastenkombination innerhalb von JabRef geöffnet werden.


#### Alt + 2

So öffnet man die Erweiterung:

1. Starte JabRef.

2. Drücke die Tastenkombination Alt + 2.

3. Das Forge-Synesis-Seitenpanel wird geöffnet.

Hinweis: Aktuell ist die Tastenkombination die einzige Möglichkeit, Forge Synesis zu öffnen. Eine Schaltfläche in der Werkzeugleiste oder eine entsprechende Menüoption ist derzeit noch nicht verfügbar.
# Gradle-Projekt neu erstellen (Rebuild)

Falls nach bestimmten Änderungen oder Aktionen Abhängigkeiten fehlen oder Probleme beim Build auftreten, kann es hilfreich sein, das Gradle-Projekt neu zu erstellen.

Führe dazu die folgenden Befehle im integrierten Terminal aus:

* cd JabRef

* ./gradlew --stop
* ./gradlew clean
* ./gradlew build