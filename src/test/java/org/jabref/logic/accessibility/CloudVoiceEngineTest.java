package org.jabref.logic.accessibility;

import org.jabref.preferences.AccessibilityPreferences;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.after;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests for {@link CloudVoiceEngine} (test plan 6.1, logic 5.3 E).
 * Only relevant if the optional cloud voice (O01) is implemented.
 *
 * Only the API from the UML diagram and the current class is used:
 *  - {@code new CloudVoiceEngine(AccessibilityPreferences)}
 *  - {@code playText(String)}, {@code pause()}, {@code setCallback(VoiceReadingCallback)}
 *  - {@code AccessibilityPreferences.getApiKey()} ("queries API key live")
 *
 * The tests written against this API are enabled. The tests that need to fake the cloud API
 * (request content, rejected key, no connection) or to read the user-facing error message
 * cannot be written yet: CloudVoiceEngine has no way to inject a fake connection and no way
 * to report an error. These tests are {@code @Disabled} until such a seam exists, for example
 * an injectable client interface and an error listener. Remove {@code @Disabled} and fill in
 * the marked parts once it is added.
 *
 * playText runs on a background thread (logic 5.3 B), so Mockito's {@code timeout} / {@code after}
 * are used instead of immediate verification.
 */
class CloudVoiceEngineTest {

    private static final int WAIT_MS = 500;

    private AccessibilityPreferences prefs;
    private VoiceReadingCallback callback;
    private CloudVoiceEngine engine;

    @BeforeEach
    void setUp() {
        prefs = mock(AccessibilityPreferences.class);
        callback = mock(VoiceReadingCallback.class);

        when(prefs.getApiKey()).thenReturn("valid-key");
        when(prefs.getVolume()).thenReturn(0.8);

        engine = new CloudVoiceEngine(prefs);
        engine.setCallback(callback);
    }

    @Test
    @Disabled("Needs a way to intercept the request sent to the cloud API (e.g. injectable client)")
    void sendsExactTextToApi() {
        String text = "This book titled Design Patterns published by Addison-Wesley in 1994. No abstract available.";

        engine.playText(text);

        // TODO: once a fake API client can be injected, capture the request and
        //       assertEquals(text, <text received by the fake client>)
        //       and assertEquals("valid-key", <API key received by the fake client>).
        verify(prefs, timeout(WAIT_MS).atLeastOnce()).getApiKey();
    }

    @Test
    void readsApiKeyLiveFromPreferences() {
        engine.playText("some text");

        // Class diagram: "CloudVoiceEngine --> AccessibilityPreferences : queries API key live"
        verify(prefs, timeout(WAIT_MS).atLeastOnce()).getApiKey();
    }

    @Test
    void reportsErrorWhenApiKeyMissing() {
        when(prefs.getApiKey()).thenReturn("");

        // JabRef must not crash (logic 5.3 E) ...
        assertDoesNotThrow(() -> engine.playText("some text"));

        // ... and nothing may be spoken
        verify(callback, after(WAIT_MS).never()).onWordSpoken(anyInt(), anyString());

        // TODO: once an error channel exists, also assert the message:
        //       "API-Key fehlt oder ist ungültig" (contains "API").
    }

    @Test
    @Disabled("Needs a fake cloud API that rejects the key (e.g. injectable client)")
    void reportsErrorWhenApiKeyInvalid() {
        when(prefs.getApiKey()).thenReturn("invalid-key");

        assertDoesNotThrow(() -> engine.playText("some text"));

        verify(callback, after(WAIT_MS).never()).onWordSpoken(anyInt(), anyString());
        // TODO: fake client answers "401 Unauthorized" -> assert the error message
        //       "API-Key fehlt oder ist ungültig" is reported (contains "API").
    }

    @Test
    @Disabled("Needs a fake cloud API that simulates a connection failure (e.g. injectable client)")
    void reportsErrorWhenNoConnection() {
        assertDoesNotThrow(() -> engine.playText("some text"));

        verify(callback, after(WAIT_MS).never()).onWordSpoken(anyInt(), anyString());
        // TODO: fake client throws java.net.ConnectException -> assert the error message
        //       "Keine Verbindung zum Cloud-Dienst" is reported (contains "Verbindung").
    }

    @Test
    void doesNotFallBackToLocalEngine() {
        when(prefs.getApiKey()).thenReturn("");

        // Any instantiation of LocalVoiceEngine while the cloud engine fails would be detected
        try (MockedConstruction<LocalVoiceEngine> localEngines = mockConstruction(LocalVoiceEngine.class)) {
            CloudVoiceEngine cloudEngine = new CloudVoiceEngine(prefs);
            cloudEngine.setCallback(callback);

            assertDoesNotThrow(() -> cloudEngine.playText("some text"));

            verify(callback, after(WAIT_MS).never()).onWordSpoken(anyInt(), anyString());
            assertTrue(localEngines.constructed().isEmpty(),
                    "CloudVoiceEngine must not automatically fall back to LocalVoiceEngine (logic 5.3 E)");
        }
    }
}
