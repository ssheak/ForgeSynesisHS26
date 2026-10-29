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
