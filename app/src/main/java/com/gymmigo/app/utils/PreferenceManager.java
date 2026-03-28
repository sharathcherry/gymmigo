package com.gymmigo.app.utils;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import java.io.IOException;
import java.security.GeneralSecurityException;

/**
 * Secure preference manager using EncryptedSharedPreferences for sensitive
 * data.
 * Stores API keys, theme preferences, and user settings.
 */
public class PreferenceManager {

    private SharedPreferences preferences;
    private SharedPreferences encryptedPreferences;

    public PreferenceManager(Context context) {
        preferences = context.getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE);

        try {
            MasterKey masterKey = new MasterKey.Builder(context)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();

            encryptedPreferences = EncryptedSharedPreferences.create(
                    context,
                    "gymmigo_secure_prefs",
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM);
        } catch (GeneralSecurityException | IOException e) {
            // Fallback to regular preferences if encryption fails
            encryptedPreferences = preferences;
        }
    }

    // API Key (encrypted)
    public void setApiKey(String apiKey) {
        encryptedPreferences.edit().putString(Constants.PREF_API_KEY, apiKey).apply();
    }

    public String getApiKey() {
        return encryptedPreferences.getString(Constants.PREF_API_KEY, "");
    }

    public boolean hasApiKey() {
        String key = getApiKey();
        return key != null && !key.isEmpty();
    }

    public void clearApiKey() {
        encryptedPreferences.edit().remove(Constants.PREF_API_KEY).apply();
    }

    // Theme Mode
    public void setThemeMode(int themeMode) {
        preferences.edit().putInt(Constants.PREF_THEME_MODE, themeMode).apply();
    }

    public int getThemeMode() {
        return preferences.getInt(Constants.PREF_THEME_MODE, Constants.THEME_SYSTEM);
    }

    // Accent Color
    public void setAccentColor(int accentColor) {
        preferences.edit().putInt(Constants.PREF_ACCENT_COLOR, accentColor).apply();
    }

    public int getAccentColor() {
        return preferences.getInt(Constants.PREF_ACCENT_COLOR, Constants.ACCENT_ORANGE);
    }

    // Units
    public void setUseMetric(boolean useMetric) {
        preferences.edit().putBoolean(Constants.PREF_USE_METRIC, useMetric).apply();
    }

    public boolean useMetric() {
        return preferences.getBoolean(Constants.PREF_USE_METRIC, true);
    }

    // Onboarding
    public void setOnboardingCompleted(boolean completed) {
        preferences.edit().putBoolean(Constants.PREF_ONBOARDING_COMPLETED, completed).apply();
    }

    public boolean isOnboardingCompleted() {
        return preferences.getBoolean(Constants.PREF_ONBOARDING_COMPLETED, false);
    }

    // User ID
    public void setUserId(long userId) {
        preferences.edit().putLong(Constants.PREF_USER_ID, userId).apply();
    }

    public long getUserId() {
        return preferences.getLong(Constants.PREF_USER_ID, -1);
    }

    // Clear all preferences
    public void clearAll() {
        preferences.edit().clear().apply();
        encryptedPreferences.edit().clear().apply();
    }
}
