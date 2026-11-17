package org.jabref.logic.accessibility;

/**
 * Callback interface used by voice engines to notify the UI
 * when a specific word is being spoken for the live highlighting.
 */
public interface VoiceReadingCallback {
  void onWordSpoken(int wordIndex, String word);
}
