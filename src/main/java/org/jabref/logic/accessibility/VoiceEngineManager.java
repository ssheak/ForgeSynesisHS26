package org.jabref.logic.accessibility;

import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import org.jabref.preferences.AccessibilityPreferences;

@Singleton
public class VoiceEngineManager {

  private final AccessibilityPreferences preferences;
  private VoiceEngine activeEngine;

  private boolean isReadingAbstract = false;

  @Inject
  public VoiceEngineManager(AccessibilityPreferences preferences) {
    this.preferences = preferences;
  }

  /**
   * The main method to start audio. The tooltip class should instead call @speakToolip instead.
   * @param text the text to be spoken
   */
  public void speak(String text) {
    if (activeEngine != null) {
      isReadingAbstract = true;
      activeEngine.playText(text);
    }
  }

  /**
   * Start the speaking for the tooltips. Use this instead because it won't speak over when an abstract
   * is being read already.
   * @param tooltipText The text to be read
   */
  public void speakTooltip(String tooltipText) {
    if (isReadingAbstract) {
      return;
    }

    if (activeEngine != null) {
      activeEngine.playText(tooltipText);
    }
  }

  public void pause() {
    if (activeEngine != null) {
      activeEngine.pause();
    }
  }

  public void stop() {
    isReadingAbstract = false;
    if (activeEngine != null) {
      activeEngine.pause();
    }
  }

  public void setActiveEngineForTesting(VoiceEngine engine) {
    this.activeEngine = engine;
  }
}
