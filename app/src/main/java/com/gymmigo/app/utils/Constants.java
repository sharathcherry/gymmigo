package com.gymmigo.app.utils;

/**
 * App-wide constants for GYMMIGO.
 */
public final class Constants {

    private Constants() {
        // Private constructor to prevent instantiation
    }

    // Shared Preferences Keys
    public static final String PREF_NAME = "gymmigo_prefs";
    public static final String PREF_API_KEY = "api_key";
    public static final String PREF_THEME_MODE = "theme_mode";
    public static final String PREF_ACCENT_COLOR = "accent_color";
    public static final String PREF_USE_METRIC = "use_metric";
    public static final String PREF_ONBOARDING_COMPLETED = "onboarding_completed";
    public static final String PREF_USER_ID = "user_id";

    // Theme Modes
    public static final int THEME_SYSTEM = 0;
    public static final int THEME_LIGHT = 1;
    public static final int THEME_DARK = 2;

    // Accent Colors
    public static final int ACCENT_ORANGE = 0;
    public static final int ACCENT_TEAL = 1;
    public static final int ACCENT_PURPLE = 2;
    public static final int ACCENT_BLUE = 3;
    public static final int ACCENT_PINK = 4;
    public static final int ACCENT_GREEN = 5;

    // Fitness Goals
    public static final String GOAL_MUSCLE_GAIN = "muscle_gain";
    public static final String GOAL_FAT_LOSS = "fat_loss";
    public static final String GOAL_STRENGTH = "strength";
    public static final String GOAL_ENDURANCE = "endurance";
    public static final String GOAL_GENERAL_FITNESS = "general_fitness";

    // Experience Levels
    public static final String LEVEL_BEGINNER = "beginner";
    public static final String LEVEL_INTERMEDIATE = "intermediate";
    public static final String LEVEL_ADVANCED = "advanced";

    // Gender Options
    public static final String GENDER_MALE = "male";
    public static final String GENDER_FEMALE = "female";
    public static final String GENDER_OTHER = "other";
    public static final String GENDER_PREFER_NOT = "prefer_not_to_say";

    // Equipment Access
    public static final String EQUIPMENT_FULL_GYM = "full_gym";
    public static final String EQUIPMENT_HOME_GYM = "home_gym";
    public static final String EQUIPMENT_MINIMAL = "minimal";
    public static final String EQUIPMENT_BODYWEIGHT = "bodyweight_only";

    // Equipment Types
    public static final String TYPE_BARBELL = "barbell";
    public static final String TYPE_DUMBBELL = "dumbbell";
    public static final String TYPE_MACHINE = "machine";
    public static final String TYPE_CABLE = "cable";
    public static final String TYPE_BODYWEIGHT = "bodyweight";
    public static final String TYPE_RESISTANCE_BANDS = "resistance_bands";

    // Muscle Groups
    public static final String MUSCLE_CHEST = "chest";
    public static final String MUSCLE_BACK = "back";
    public static final String MUSCLE_SHOULDERS = "shoulders";
    public static final String MUSCLE_BICEPS = "biceps";
    public static final String MUSCLE_TRICEPS = "triceps";
    public static final String MUSCLE_LEGS = "legs";
    public static final String MUSCLE_CORE = "core";

    // Split Types
    public static final String SPLIT_PUSH_PULL_LEGS = "push_pull_legs";
    public static final String SPLIT_UPPER_LOWER = "upper_lower";
    public static final String SPLIT_FULL_BODY = "full_body";
    public static final String SPLIT_BRO_SPLIT = "bro_split";
    public static final String SPLIT_CUSTOM = "custom";

    // Days of Week
    public static final String[] DAYS_OF_WEEK = {
            "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"
    };

    // Default Values
    public static final int DEFAULT_SETS = 3;
    public static final String DEFAULT_REPS = "10";
    public static final int DEFAULT_REST_SECONDS = 90;
    public static final int DEFAULT_WORKOUT_DAYS = 4;

    // Analytics
    public static final int ANALYTICS_WEEK_DAYS = 7;
    public static final int ANALYTICS_MONTH_DAYS = 30;

    // UI
    public static final int RECENT_WORKOUTS_LIMIT = 5;
    public static final int EXERCISE_SEARCH_DELAY_MS = 300;
}
