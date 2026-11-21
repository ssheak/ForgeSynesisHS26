package org.jabref.preferences;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Tests for {@link AccessibilityPreferences} (test plan 6.1, /F80/, logic 5.3 E).
 *
 * Only the API from the UML diagram is used:
 *  - {@code AccessibilityPreferences(PreferencesService)}
 *  - {@code getVolume()}, {@code getApiKey()}, {@code getEngineType()},
 *    {@code isHighContrastEnabled()}, {@code isPlayTooltips()}
 *
 * The generic accessors {@code get(String)} and {@code getBoolean(String)} are not part of the
 * {@code PreferencesService} interface but of its implementation {@link JabRefPreferences}
 * (class diagram: {@code PreferencesService <|.. JabRefPreferences}). The fake is therefore a
 * mock of JabRefPreferences, which is still a PreferencesService and can be passed to the constructor.
 *
 * The UML has no setters. "Storing" is therefore tested from the storage side: the fake service
 * is pre-filled with values (as if JabRef had saved them earlier) and a NEW AccessibilityPreferences
 * instance has to read them back (= restart of JabRef, logic 5.3 E).
 *
 * The real preference keys are not part of the documentation. The fake service therefore matches
 * keys by a keyword (e.g. any key containing "volume"), so the tests do not depend on exact key names.
 *
 * ADAPT if needed: the volume representation. Logic 5.3 E says "0 to 100 %, default 80 %" and the
 * UML returns a double. These tests assume a value between 0.0 and 1.0 (default 0.8).
 */
class AccessibilityPreferencesTest {

    private static final double DELTA = 0.0001;

    /** keyword (lower case) -> stored value */
    private final Map<String, String> stored = new HashMap<>();
    private JabRefPreferences service;

    @BeforeEach
    void setUp() {
        stored.clear();
        service = mock(JabRefPreferences.class);
        when(service.get(anyString())).thenAnswer(inv -> lookup(inv.getArgument(0)));
        when(service.getBoolean(anyString())).thenAnswer(inv -> Boolean.parseBoolean(lookup(inv.getArgument(0))));
    }

    /** Returns the stored value of the first keyword contained in the key, or null if nothing is stored. */
    private String lookup(String key) {
        String lowerKey = key.toLowerCase(Locale.ROOT);
        return stored.entrySet().stream()
                .filter(entry -> lowerKey.contains(entry.getKey()))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse(null);
    }

    private AccessibilityPreferences newPreferences() {
        return new AccessibilityPreferences(service);
    }

    @Test
    void returnsDefaultValuesOnFirstStart() {
        // Nothing stored: the fake returns null / false for every key
        AccessibilityPreferences prefs = newPreferences();

        // Default is 80 % (logic 5.3 E)
        assertEquals(0.8, prefs.getVolume(), DELTA);
        // Local engine by default, so the basic features work offline (logic 5.3 E)
        assertNotNull(prefs.getEngineType());
        assertEquals("local", prefs.getEngineType().toLowerCase(Locale.ROOT));
        // No API key on first start
        String apiKey = prefs.getApiKey();
        assertTrue(apiKey == null || apiKey.isEmpty());
        // High contrast is off by default
        assertFalse(prefs.isHighContrastEnabled());
        // Audio tooltips are off by default (use case 2: the user enables them)
        assertFalse(prefs.isPlayTooltips());
    }

    @Test
    void storesAndLoadsVolume() {
        stored.put("volume", "0.35");

        // New instance on the same storage = restart of JabRef
        AccessibilityPreferences prefs = newPreferences();

        assertEquals(0.35, prefs.getVolume(), DELTA);
    }

    @Test
    void storesAndLoadsAllSettings() {
        stored.put("volume", "0.2");
        stored.put("api", "my-secret-key");
        stored.put("engine", "cloud");
        stored.put("contrast", "true");
        stored.put("tooltip", "true");

        // New instance on the same storage = restart of JabRef
        AccessibilityPreferences prefs = newPreferences();

        assertEquals(0.2, prefs.getVolume(), DELTA);
        assertEquals("my-secret-key", prefs.getApiKey());
        assertEquals("cloud", prefs.getEngineType().toLowerCase(Locale.ROOT));
        assertTrue(prefs.isHighContrastEnabled());
        assertTrue(prefs.isPlayTooltips());
    }
}
