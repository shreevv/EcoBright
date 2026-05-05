package com.example.ecobright.firebase;

import com.example.ecobright.models.UserProfile;
import com.google.firebase.database.DatabaseReference;

/*
 * UserRepository handles all database operations related to:
 * - User profile
 * - Tasks
 * - Focus sessions
 * - Environment logs
 *
 * Keeps Activities clean and scalable.
 */
public class UserRepository {

    private final DatabaseReference rootDatabaseReference;
    private final String currentUserId;

    public interface DatabaseCallback {
        void onSuccess();
        void onFailure();
    }

    public UserRepository() {
        rootDatabaseReference = FirebaseHelper.getFirebaseDatabaseRootReference();
        currentUserId = FirebaseHelper.getCurrentUserId();
    }

    /*
     * Save user profile after registration
     */
    public void saveUserProfile(UserProfile userProfileObject, DatabaseCallback callback) {

        if (currentUserId == null) {
            callback.onFailure();
            return;
        }

        rootDatabaseReference
                .child(FirebaseHelper.NODE_USERS)
                .child(currentUserId)
                .child(FirebaseHelper.NODE_PROFILE)
                .setValue(userProfileObject)
                .addOnSuccessListener(unused -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onFailure());
    }

    /*
     * Add task to database
     */
    public void addTask(Object taskObject, DatabaseCallback callback) {

        if (currentUserId == null) {
            callback.onFailure();
            return;
        }

        String generatedTaskId = rootDatabaseReference
                .child(FirebaseHelper.NODE_USERS)
                .child(currentUserId)
                .child(FirebaseHelper.NODE_TASKS)
                .push()
                .getKey();

        if (generatedTaskId == null) {
            callback.onFailure();
            return;
        }

        rootDatabaseReference
                .child(FirebaseHelper.NODE_USERS)
                .child(currentUserId)
                .child(FirebaseHelper.NODE_TASKS)
                .child(generatedTaskId)
                .setValue(taskObject)
                .addOnSuccessListener(unused -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onFailure());
    }

    /*
     * Save focus session
     */
    public void saveFocusSession(Object focusSessionObject, DatabaseCallback callback) {

        if (currentUserId == null) {
            callback.onFailure();
            return;
        }

        String generatedSessionId = rootDatabaseReference
                .child(FirebaseHelper.NODE_USERS)
                .child(currentUserId)
                .child(FirebaseHelper.NODE_FOCUS_SESSIONS)
                .push()
                .getKey();

        if (generatedSessionId == null) {
            callback.onFailure();
            return;
        }

        rootDatabaseReference
                .child(FirebaseHelper.NODE_USERS)
                .child(currentUserId)
                .child(FirebaseHelper.NODE_FOCUS_SESSIONS)
                .child(generatedSessionId)
                .setValue(focusSessionObject)
                .addOnSuccessListener(unused -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onFailure());
    }

    /*
     * Save environment log
     */
    public void saveEnvironmentLog(Object environmentLogObject, DatabaseCallback callback) {

        if (currentUserId == null) {
            callback.onFailure();
            return;
        }

        String generatedLogId = rootDatabaseReference
                .child(FirebaseHelper.NODE_USERS)
                .child(currentUserId)
                .child(FirebaseHelper.NODE_ENVIRONMENT_LOGS)
                .push()
                .getKey();

        if (generatedLogId == null) {
            callback.onFailure();
            return;
        }

        rootDatabaseReference
                .child(FirebaseHelper.NODE_USERS)
                .child(currentUserId)
                .child(FirebaseHelper.NODE_ENVIRONMENT_LOGS)
                .child(generatedLogId)
                .setValue(environmentLogObject)
                .addOnSuccessListener(unused -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onFailure());
    }
}
