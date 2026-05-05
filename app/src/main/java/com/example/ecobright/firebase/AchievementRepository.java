package com.example.ecobright.firebase;

import androidx.annotation.NonNull;

import com.example.ecobright.models.Achievement;
import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.List;

/*
 * AchievementRepository handles:
 * - Loading achievements
 * - Saving new achievements
 * - Updating progress / completion
 *
 * Firebase path:
 * users/{userId}/achievements/{achievementId}
 */
public class AchievementRepository {

    private final DatabaseReference rootDatabaseReference;
    private final String currentUserId;

    public interface AchievementListCallback {
        void onSuccess(List<Achievement> achievementList);
        void onFailure();
    }

    public interface AchievementOperationCallback {
        void onSuccess();
        void onFailure();
    }

    public AchievementRepository() {
        rootDatabaseReference = FirebaseHelper.getFirebaseDatabaseRootReference();
        currentUserId = FirebaseHelper.getCurrentUserId();
    }

    /*
     * Load all achievements (realtime)
     */
    public void loadAllAchievements(@NonNull AchievementListCallback callback) {

        if (currentUserId == null) {
            callback.onFailure();
            return;
        }

        rootDatabaseReference
                .child(FirebaseHelper.NODE_USERS)
                .child(currentUserId)
                .child(FirebaseHelper.NODE_ACHIEVEMENTS)
                .addValueEventListener(new ValueEventListener() {

                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {

                        List<Achievement> achievementList = new ArrayList<>();

                        for (DataSnapshot dataSnapshot : snapshot.getChildren()) {

                            Achievement achievementObject =
                                    dataSnapshot.getValue(Achievement.class);

                            if (achievementObject != null) {
                                achievementList.add(achievementObject);
                            }
                        }

                        callback.onSuccess(achievementList);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        callback.onFailure();
                    }
                });
    }

    /*
     * Save a new achievement
     */
    public void saveAchievement(@NonNull Achievement achievementObject,
                                @NonNull AchievementOperationCallback callback) {

        if (currentUserId == null) {
            callback.onFailure();
            return;
        }

        String generatedAchievementId = rootDatabaseReference
                .child(FirebaseHelper.NODE_USERS)
                .child(currentUserId)
                .child(FirebaseHelper.NODE_ACHIEVEMENTS)
                .push()
                .getKey();

        if (generatedAchievementId == null) {
            callback.onFailure();
            return;
        }

        achievementObject.setAchievementId(generatedAchievementId);

        rootDatabaseReference
                .child(FirebaseHelper.NODE_USERS)
                .child(currentUserId)
                .child(FirebaseHelper.NODE_ACHIEVEMENTS)
                .child(generatedAchievementId)
                .setValue(achievementObject)
                .addOnSuccessListener(unused -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onFailure());
    }

    /*
     * Update achievement progress and completion status
     */
    public void updateAchievementProgress(@NonNull String achievementId,
                                          int progressValue,
                                          boolean completionStatus,
                                          @NonNull AchievementOperationCallback callback) {

        if (currentUserId == null) {
            callback.onFailure();
            return;
        }

        rootDatabaseReference
                .child(FirebaseHelper.NODE_USERS)
                .child(currentUserId)
                .child(FirebaseHelper.NODE_ACHIEVEMENTS)
                .child(achievementId)
                .child(FirebaseHelper.FIELD_PROGRESS_VALUE)
                .setValue(progressValue)
                .addOnSuccessListener(unused -> {

                    rootDatabaseReference
                            .child(FirebaseHelper.NODE_USERS)
                            .child(currentUserId)
                            .child(FirebaseHelper.NODE_ACHIEVEMENTS)
                            .child(achievementId)
                            .child(FirebaseHelper.FIELD_COMPLETED)
                            .setValue(completionStatus)
                            .addOnSuccessListener(unused2 -> callback.onSuccess())
                            .addOnFailureListener(e -> callback.onFailure());

                })
                .addOnFailureListener(e -> callback.onFailure());
    }
}
