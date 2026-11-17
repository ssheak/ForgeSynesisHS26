package org.jabref.logic.accessibility;

public abstract class VoiceEngine {

  protected VoiceReadingCallback callback;

  public void setCallback(VoiceReadingCallback callback) {
    this.callback = callback;
  }

  public abstract void playText(String text);

  public abstract void pause();
}
