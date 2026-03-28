package com.gymmigo.app;

import android.app.Application;

import com.gymmigo.app.data.local.AppDatabase;
import com.gymmigo.app.utils.ThemeManager;

/**
 * Application class for GYMMIGO.
 * Initializes database and applies theme on startup.
 */
public class GymmigoApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        // Initialize database (triggers callback to populate default exercises)
        AppDatabase.getInstance(this);

        // Apply saved theme
        ThemeManager themeManager = new ThemeManager(this);
        themeManager.applyTheme();
    }
}
