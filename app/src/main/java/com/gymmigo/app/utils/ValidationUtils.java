package com.gymmigo.app.utils;

import android.text.TextUtils;

/**
 * Utility class for input validation.
 */
public final class ValidationUtils {

    private ValidationUtils() {
        // Private constructor to prevent instantiation
    }

    /**
     * Validate age input (1-120 years).
     */
    public static boolean isValidAge(String ageStr) {
        if (TextUtils.isEmpty(ageStr)) {
            return false;
        }
        try {
            int age = Integer.parseInt(ageStr.trim());
            return age >= 1 && age <= 120;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Validate height input (50-300 cm).
     */
    public static boolean isValidHeight(String heightStr) {
        if (TextUtils.isEmpty(heightStr)) {
            return false;
        }
        try {
            float height = Float.parseFloat(heightStr.trim());
            return height >= 50 && height <= 300;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Validate weight input (20-500 kg).
     */
    public static boolean isValidWeight(String weightStr) {
        if (TextUtils.isEmpty(weightStr)) {
            return false;
        }
        try {
            float weight = Float.parseFloat(weightStr.trim());
            return weight >= 20 && weight <= 500;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Validate reps input (1-100).
     */
    public static boolean isValidReps(String repsStr) {
        if (TextUtils.isEmpty(repsStr)) {
            return false;
        }
        try {
            int reps = Integer.parseInt(repsStr.trim());
            return reps >= 1 && reps <= 100;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Validate sets input (1-20).
     */
    public static boolean isValidSets(String setsStr) {
        if (TextUtils.isEmpty(setsStr)) {
            return false;
        }
        try {
            int sets = Integer.parseInt(setsStr.trim());
            return sets >= 1 && sets <= 20;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Validate workout weight input (0-1000 kg).
     */
    public static boolean isValidWorkoutWeight(String weightStr) {
        if (TextUtils.isEmpty(weightStr)) {
            return true; // Weight can be 0 for bodyweight exercises
        }
        try {
            float weight = Float.parseFloat(weightStr.trim());
            return weight >= 0 && weight <= 1000;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Validate rest time input (0-600 seconds).
     */
    public static boolean isValidRestTime(String restStr) {
        if (TextUtils.isEmpty(restStr)) {
            return true; // Rest can be optional
        }
        try {
            int rest = Integer.parseInt(restStr.trim());
            return rest >= 0 && rest <= 600;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Validate workout days per week (1-7).
     */
    public static boolean isValidWorkoutDays(int days) {
        return days >= 1 && days <= 7;
    }

    /**
     * Validate plan name (not empty, max 50 chars).
     */
    public static boolean isValidPlanName(String name) {
        if (TextUtils.isEmpty(name)) {
            return false;
        }
        String trimmed = name.trim();
        return trimmed.length() >= 1 && trimmed.length() <= 50;
    }

    /**
     * Validate exercise name (not empty, max 100 chars).
     */
    public static boolean isValidExerciseName(String name) {
        if (TextUtils.isEmpty(name)) {
            return false;
        }
        String trimmed = name.trim();
        return trimmed.length() >= 1 && trimmed.length() <= 100;
    }

    /**
     * Validate API key format (not empty, reasonable length).
     */
    public static boolean isValidApiKey(String apiKey) {
        if (TextUtils.isEmpty(apiKey)) {
            return false;
        }
        String trimmed = apiKey.trim();
        return trimmed.length() >= 10 && trimmed.length() <= 200;
    }

    /**
     * Parse integer safely with default value.
     */
    public static int parseIntSafe(String str, int defaultValue) {
        if (TextUtils.isEmpty(str)) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(str.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * Parse float safely with default value.
     */
    public static float parseFloatSafe(String str, float defaultValue) {
        if (TextUtils.isEmpty(str)) {
            return defaultValue;
        }
        try {
            return Float.parseFloat(str.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
