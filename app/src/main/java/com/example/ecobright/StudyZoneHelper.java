package com.example.ecobright;

import android.content.SharedPreferences;
import android.location.Location;

import androidx.annotation.Nullable;

public final class StudyZoneHelper {

    public static final String STUDY_ZONE_NAME = "6RX7+3F Kapriwas, Haryana";
    // TODO verify exact coordinates for 6RX7+3F Kapriwas, Haryana.
    @Nullable
    public static final Double STUDY_ZONE_LATITUDE = null;
    @Nullable
    public static final Double STUDY_ZONE_LONGITUDE = null;

    public static final int DEFAULT_STUDY_ZONE_RADIUS_METERS = 300;
    public static final int MIN_STUDY_ZONE_RADIUS_METERS = 50;
    public static final int MAX_STUDY_ZONE_RADIUS_METERS = 1000;

    public static final String PREF_ZEN_MODE_ACTIVE = "zen_mode_active";
    public static final String PREF_ZEN_MODE_ENABLED = "zen_mode_enabled";
    public static final String PREF_DEMO_ALWAYS_IN_STUDY_ZONE = "demo_always_in_study_zone";
    public static final String PREF_LIGHT_LOW_THRESHOLD = "light_low_threshold";
    public static final String PREF_LIGHT_HIGH_THRESHOLD = "light_high_threshold";
    public static final String PREF_NOISE_THRESHOLD = "noise_threshold";
    public static final String PREF_STUDY_ZONE_RADIUS = "study_zone_radius";

    public static final int DEFAULT_LIGHT_LOW_THRESHOLD = 200;
    public static final int DEFAULT_LIGHT_HIGH_THRESHOLD = 1200;
    public static final int DEFAULT_NOISE_THRESHOLD = 70;

    private StudyZoneHelper() {
    }

    public static boolean hasExactCoordinates() {
        return STUDY_ZONE_LATITUDE != null && STUDY_ZONE_LONGITUDE != null;
    }

    @Nullable
    public static Float getDistanceMeters(@Nullable Location location) {
        if (location == null || !hasExactCoordinates()) {
            return null;
        }

        float[] result = new float[1];
        Location.distanceBetween(
                location.getLatitude(),
                location.getLongitude(),
                STUDY_ZONE_LATITUDE,
                STUDY_ZONE_LONGITUDE,
                result
        );
        return result[0];
    }

    public static int getStudyZoneRadius(SharedPreferences sharedPreferences) {
        int saved = sharedPreferences.getInt(PREF_STUDY_ZONE_RADIUS, DEFAULT_STUDY_ZONE_RADIUS_METERS);
        return Math.max(MIN_STUDY_ZONE_RADIUS_METERS, Math.min(MAX_STUDY_ZONE_RADIUS_METERS, saved));
    }

    public static boolean isDemoAlwaysInStudyZone(SharedPreferences sharedPreferences) {
        return sharedPreferences.getBoolean(PREF_DEMO_ALWAYS_IN_STUDY_ZONE, true);
    }

    public static void ensureDemoModeDefault(SharedPreferences sharedPreferences) {
        if (!sharedPreferences.contains(PREF_DEMO_ALWAYS_IN_STUDY_ZONE)) {
            sharedPreferences.edit().putBoolean(PREF_DEMO_ALWAYS_IN_STUDY_ZONE, true).apply();
        }
    }
}
