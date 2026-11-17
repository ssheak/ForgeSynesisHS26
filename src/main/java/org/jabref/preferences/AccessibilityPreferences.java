package org.jabref.preferences;

import org.apache.commons.lang3.NotImplementedException;

/**
 * Manages the accessibility related preferences in the settings of JabRef
 */

public class AccessibilityPreferences {
    private PreferencesService prefs;

    public AccessibilityPreferences(PreferencesService prefs) {

    }

    public double getVolume() {
        throw new NotImplementedException();
    }

    public String getApiKey() {
        throw new NotImplementedException();
    }

    public String getEngineType() {
        throw new NotImplementedException();
    }

    public boolean isHighContrastEnabled() {
        throw new NotImplementedException();
    }

    public boolean isPlayTooltips() {
        throw new NotImplementedException();
    }
}
