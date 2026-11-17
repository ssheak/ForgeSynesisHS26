package org.jabref.logic.accessibility;

import org.jabref.preferences.AccessibilityPreferences;

public class CloudVoiceEngine extends VoiceEngine {

  private final AccessibilityPreferences preferences;

  public CloudVoiceEngine(AccessibilityPreferences preferences) {
    this.preferences = preferences;
  }

  @Override
  public void playText(String text) {
    String apiKey = preferences.getApiKey();

    // TODO: Implement cloud API call
  }

  @Override
  public void pause() {
    // TODO: Implement
  }
}
