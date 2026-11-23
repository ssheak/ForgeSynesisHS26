package org.jabref.logic.accessibility;

import org.jabref.preferences.AccessibilityPreferences;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.when;

class VoiceEngineManagerTest {

  private AccessibilityPreferences prefs;
  private FakeVoiceEngine fakeEngine;
  private VoiceEngineManager manager;

  @BeforeEach
  void setUp() {
    prefs = mock(AccessibilityPreferences.class);
    when(prefs.getEngineType()).thenReturn("local");
    when(prefs.getVolume()).thenReturn(1.0);
    when(prefs.isPlayTooltips()).thenReturn(true);

    fakeEngine = new FakeVoiceEngine();
    manager = new VoiceEngineManager(prefs);
    manager.setActiveEngineForTesting(fakeEngine);
  }

  @Test
  void usesLocalEngineByDefault() {
    when(prefs.getEngineType()).thenReturn("local");
    try (MockedConstruction<LocalVoiceEngine> mocked = mockConstruction(LocalVoiceEngine.class)) {
      VoiceEngineManager localMgr = new VoiceEngineManager(prefs);
      localMgr.speak("Test");
      assertEquals(1, mocked.constructed().size());
    }
  }

  @Test
  void usesEngineConfiguredInPreferences() {
    when(prefs.getEngineType()).thenReturn("cloud");
    when(prefs.getApiKey()).thenReturn("key");
    try (MockedConstruction<CloudVoiceEngine> mocked = mockConstruction(CloudVoiceEngine.class)) {
      VoiceEngineManager cloudMgr = new VoiceEngineManager(prefs);
      cloudMgr.speak("Test");
      assertEquals(1, mocked.constructed().size());
    }
  }

  @Test
  void speakDelegatesTextToActiveEngine() {
    String text = "This book titled Design Patterns published in 1994.";
    manager.speak(text);
    assertEquals(text, fakeEngine.getLastPlayedText());
  }

  @Test
  void pauseDelegatesToActiveEngine() {
    manager.speak("Some text");
    manager.pause();
    assertTrue(fakeEngine.isPaused());
  }

  @Test
  void speakConsecutiveCallsInterruptsPrevious() {
    manager.speak("First text");
    manager.speak("Second text");
    assertTrue(fakeEngine.isPaused());
    assertEquals("Second text", fakeEngine.getLastPlayedText());
  }

  @Test
  void tooltipSpokenWhenIdle() {
    manager.speakTooltip("Save Library");
    assertEquals("Save Library", fakeEngine.getLastPlayedText());
  }

  @Test
  void tooltipIgnoredWhilePlaying() {
    manager.speak("Important abstract text currently playing.");
    manager.speakTooltip("New Entry Button");
    assertEquals("Important abstract text currently playing.", fakeEngine.getLastPlayedText());
  }

  @Test
  void tooltipIgnoredWhenDisabledInPreferences() {
    when(prefs.isPlayTooltips()).thenReturn(false);
    manager.speakTooltip("Help button");
    assertEquals(null, fakeEngine.getLastPlayedText());
  }

  @Test
  void doesNotCrashOnNullOrEmptyText() {
    assertDoesNotThrow(() -> manager.speak(null));
    assertDoesNotThrow(() -> manager.speak(""));
    assertDoesNotThrow(() -> manager.speakTooltip(null));
    assertDoesNotThrow(() -> manager.speakTooltip("   "));
  }

  private static class FakeVoiceEngine extends VoiceEngine {
    private String lastPlayedText;
    private boolean paused = false;

    @Override
    public void playText(String text) {
      this.lastPlayedText = text;
      this.paused = false;
    }

    @Override
    public void pause() {
      this.paused = true;
    }

    public String getLastPlayedText() {
      return lastPlayedText;
    }

    public boolean isPaused() {
      return paused;
    }
  }
}
