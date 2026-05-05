package com.example.ecobright.firebase;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

/*
 * FirebaseHelper provides centralized access to:
 * - FirebaseAuth
 * - FirebaseDatabase root reference
 *
 * This avoids repeating initialization in every Activity.
 */
public class FirebaseHelper {

    public static final String NODE_USERS = "users";
    public static final String NODE_PROFILE = "profile";
    public static final String NODE_TASKS = "tasks";
    public static final String NODE_FOCUS_SESSIONS = "focusSessions";
    public static final String NODE_ACHIEVEMENTS = "achievements";
    public static final String NODE_SETTINGS = "settings";
    public static final String NODE_ENVIRONMENT_LOGS = "environmentLogs";

    public static final String FIELD_TASK_ID = "taskId";
    public static final String FIELD_TITLE = "title";
    public static final String FIELD_DESCRIPTION = "description";
    public static final String FIELD_COMPLETED = "completed";
    public static final String FIELD_CREATED_AT = "createdAt";
    public static final String FIELD_PROGRESS_VALUE = "progressValue";
    public static final String FIELD_DURATION_MINUTES = "durationMinutes";
    public static final String FIELD_DEEP_FOCUS_MINUTES = "deepFocusMinutes";
    public static final String FIELD_INTERRUPTIONS = "interruptions";
    public static final String FIELD_AVG_LUX = "avgLux";
    public static final String FIELD_AVG_NOISE = "avgNoise";
    public static final String FIELD_DATE = "date";
    public static final String FIELD_LUX = "lux";
    public static final String FIELD_NOISE_LEVEL = "noiseLevel";
    public static final String FIELD_LOCATION_NAME = "locationName";
    public static final String FIELD_TIMESTAMP = "timestamp";
    public static final String FIELD_NOTIFICATIONS = "notifications";
    public static final String FIELD_ZEN_MODE = "zenMode";

    public static final String ANALYTICS_SESSION_LABEL = "Session";

    private static FirebaseAuth firebaseAuthInstance;
    private static DatabaseReference firebaseDatabaseRootReference;

    /*
     * Returns singleton instance of FirebaseAuth
     */
    public static FirebaseAuth getFirebaseAuthInstance() {

        if (firebaseAuthInstance == null) {
            firebaseAuthInstance = FirebaseAuth.getInstance();
        }

        return firebaseAuthInstance;
    }

    /*
     * Returns root database reference
     */
    public static DatabaseReference getFirebaseDatabaseRootReference() {

        if (firebaseDatabaseRootReference == null) {
            firebaseDatabaseRootReference = FirebaseDatabase.getInstance().getReference();
        }

        return firebaseDatabaseRootReference;
    }

    /*
     * Returns current logged-in user ID
     */
    public static String getCurrentUserId() {
        FirebaseAuth firebaseAuth = getFirebaseAuthInstance();

        if (firebaseAuth.getCurrentUser() != null) {
            return firebaseAuth.getCurrentUser().getUid();
        }

        return null;
    }
}
