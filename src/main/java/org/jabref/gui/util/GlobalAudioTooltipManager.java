package org.jabref.gui.util;

import javafx.animation.PauseTransition;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.util.Duration;

import org.apache.commons.lang3.NotImplementedException;
import org.jabref.logic.accessibility.VoiceEngineManager;
import org.jabref.preferences.AccessibilityPreferences;

public final class GlobalAudioTooltipManager {

    private static final Duration HOVER_DELAY = Duration.millis(500);

    private static PauseTransition hoverTimer;

    private GlobalAudioTooltipManager() {
        // Utility class, no instances
    }

    public static void initialize(Scene scene, VoiceEngineManager manager, AccessibilityPreferences prefs) {
        hoverTimer = new PauseTransition(HOVER_DELAY);

        throw new NotImplementedException();
    }

    private static void onHover(Node node, VoiceEngineManager manager, AccessibilityPreferences prefs) {
        throw new NotImplementedException();
    }

    private static void onExit(VoiceEngineManager manager) {
        throw new NotImplementedException();
    }
}
