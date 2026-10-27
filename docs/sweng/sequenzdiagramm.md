```mermaid
sequenceDiagram
    actor User
    participant AccessibilityTab as AccessibilityTab
    participant BibEntry as BibEntry
    participant Preferences as AccessibilitySettings
    participant  VoiceEngine as VoiceEngine

    User->>AccessibilityTab: opens "Entry Editor's accessibility tab"
    AccessibilityTab->>BibEntry: Uses methods "shouldShow" and "bindToEntry" within EntryEditorTab to take data from entryEditor
    BibEntry->>AccessibilityTab:Returns formatted Entry as String
    User->>Preferences: Clicks a button within new Accessibility settings menu
    Preferences->>VoiceEngine: Chooses between Local engine or Cloud engine (by adding API key from user). 

    alt User changes voices from settings 
        User->>Preferences: User chooses a different voice in the settings menu
        Preferences->>VoiceEngine: Takes the right engine for the chosen voice
    end
    
    alt User changes Accessibility Settings
        User->>AccessibilityTab: Changes to new high contrast
        User->>AccessibilityTab: User changes volume
        User->>AccessibilityTab: User changes font size
    end
    
    AccessibilityTab-->>User: Entry read out loud
```
