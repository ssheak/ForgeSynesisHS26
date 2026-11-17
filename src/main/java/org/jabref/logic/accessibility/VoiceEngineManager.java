package org.jabref.logic.accessibility;

import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import org.jabref.preferences.AccessibilityPreferences;

@Singleton
public class VoiceEngineManager {

    private final AccessibilityPreferences preferences;
    private VoiceEngine activeEngine;

    @Inject
    public VoiceEngineManager(AccessibilityPreferences preferences) {
        this.preferences = preferences;
    }

    public void speak(String text) {
        if (activeEngine != null) {
            activeEngine.playText(text);
        }
    }

    public void pause() {
        if (activeEngine != null) {
            activeEngine.pause();
        }
    }
}
