package com.example.ecobright.firebase;

import androidx.annotation.NonNull;

import com.example.ecobright.models.FocusSession;
import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.List;

/*
 * SessionRepository handles:
 * - Saving focus sessions
 * - Loading session history
 *
 * Firebase path:
 * users/{userId}/focusSessions/{sessionId}
 */
public class SessionRepository {

    private final DatabaseReference rootDatabaseReference;
    private final String currentUserId;

    public interface SessionListCallback {
        void onSuccess(List<FocusSession> sessionList);
        void onFailure();
    }

    public interface SessionOperationCallback {
        void onSuccess();
        void onFailure();
    }

    public SessionRepository() {
        rootDatabaseReference = FirebaseHelper.getFirebaseDatabaseRootReference();
        currentUserId = FirebaseHelper.getCurrentUserId();
    }

    /*
     * Save completed focus session
     */
    public void saveFocusSession(@NonNull FocusSession focusSessionObject,
                                 @NonNull SessionOperationCallback callback) {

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

        focusSessionObject.setSessionId(generatedSessionId);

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
     * Load all sessions for analytics
     */
    public void loadAllFocusSessions(@NonNull SessionListCallback callback) {

        if (currentUserId == null) {
            callback.onFailure();
            return;
        }

        rootDatabaseReference
                .child(FirebaseHelper.NODE_USERS)
                .child(currentUserId)
                .child(FirebaseHelper.NODE_FOCUS_SESSIONS)
                .addValueEventListener(new ValueEventListener() {

                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {

                        List<FocusSession> sessionList = new ArrayList<>();

                        for (DataSnapshot sessionSnapshot : snapshot.getChildren()) {

                            FocusSession sessionObject =
                                    sessionSnapshot.getValue(FocusSession.class);

                            if (sessionObject != null) {
                                sessionList.add(sessionObject);
                            }
                        }

                        callback.onSuccess(sessionList);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        callback.onFailure();
                    }
                });
    }
}
