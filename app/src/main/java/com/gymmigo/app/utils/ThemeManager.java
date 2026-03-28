package com.gymmigo.app.utils;

import android.app.Activity;
import android.content.Context;

import androidx.appcompat.app.AppCompatDelegate;

/**
 * Manages theme switching and accent color customization.
 */
public class ThemeManager {

    private final PreferenceManager preferenceManager;

    public ThemeManager(Context context) {
        this.preferenceManager = new PreferenceManager(context);
    }

    /**
     * Apply the saved theme mode (light/dark/system).
     */
    public void applyTheme() {
        int themeMode = preferenceManager.getThemeMode();
        switch (themeMode) {
            case Constants.THEME_LIGHT:
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                break;
            case Constants.THEME_DARK:
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                break;
            case Constants.THEME_SYSTEM:
            default:
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
                break;
        }
    }

    /**
     * Set and apply a new theme mode.
     */
    public void setThemeMode(int themeMode) {
        preferenceManager.setThemeMode(themeMode);
        applyTheme();
    }

    /**
     * Get current theme mode.
     */
    public int getThemeMode() {
        return preferenceManager.getThemeMode();
    }

    /**
     * Set accent color preference.
     */
    public void setAccentColor(int accentColor) {
        preferenceManager.setAccentColor(accentColor);
    }

    /**
     * Get current accent color.
     */
    public int getAccentColor() {
        return preferenceManager.getAccentColor();
    }

    /**
     * Get accent color resource ID based on preference.
     */
    public int getAccentColorResId() {
        int accent = preferenceManager.getAccentColor();
        switch (accent) {
            case Constants.ACCENT_TEAL:
                return com.gymmigo.app.R.color.accent_teal;
            case Constants.ACCENT_PURPLE:
                return com.gymmigo.app.R.color.accent_purple;
            case Constants.ACCENT_BLUE:
                return com.gymmigo.app.R.color.accent_blue;
            case Constants.ACCENT_PINK:
                return com.gymmigo.app.R.color.accent_pink;
            case Constants.ACCENT_GREEN:
                return com.gymmigo.app.R.color.accent_green;
            case Constants.ACCENT_ORANGE:
            default:
                return com.gymmigo.app.R.color.accent_orange;
        }
    }

    /**
     * Check if dark mode is currently active.
     */
    public boolean isDarkMode() {
        int nightMode = AppCompatDelegate.getDefaultNightMode();
        return nightMode == AppCompatDelegate.MODE_NIGHT_YES;
    }

    /**
     * Get theme mode display name.
     */
    public static String getThemeModeDisplayName(int themeMode) {
        switch (themeMode) {
            case Constants.THEME_LIGHT:
                return "Light";
            case Constants.THEME_DARK:
                return "Dark";
            case Constants.THEME_SYSTEM:
            default:
                return "System Default";
        }
    }

    /**
     * Get accent color display name.
     */
    public static String getAccentColorDisplayName(int accentColor) {
        switch (accentColor) {
            case Constants.ACCENT_TEAL:
                return "Teal";
            case Constants.ACCENT_PURPLE:
                return "Purple";
            case Constants.ACCENT_BLUE:
                return "Blue";
            case Constants.ACCENT_PINK:
                return "Pink";
            case Constants.ACCENT_GREEN:
                return "Green";
            case Constants.ACCENT_ORANGE:
            default:
                return "Orange";
        }
    }
}
