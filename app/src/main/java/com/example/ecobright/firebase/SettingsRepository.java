package com.example.ecobright.firebase;

import androidx.annotation.NonNull;

import com.example.ecobright.models.SettingItem;
import com.google.firebase.database.*;

import java.util.HashMap;
import java.util.List;

/*
 * SettingsRepository handles:
 * - Loading user settings
 * - Updating individual settings
 * - Bulk update for multiple settings
 *
 * Firebase path:
 * users/{userId}/settings/{key}
 */
public class SettingsRepository {

    private final DatabaseReference rootDatabaseReference;
    private final String currentUserId;

    public interface SettingsLoadCallback {
        void onSuccess(DataSnapshot settingsSnapshot);
        void onFailure();
    }

    public interface SettingsOperationCallback {
        void onSuccess();
        void onFailure();
    }

    public SettingsRepository() {
        rootDatabaseReference = FirebaseHelper.getFirebaseDatabaseRootReference();
        currentUserId = FirebaseHelper.getCurrentUserId();
    }

    /*
     * Load all settings once (single fetch)
     */
    public void loadAllSettingsOnce(@NonNull SettingsLoadCallback callback) {

        if (currentUserId == null) {
            callback.onFailure();
            return;
        }

        rootDatabaseReference
                .child(FirebaseHelper.NODE_USERS)
                .child(currentUserId)
                .child(FirebaseHelper.NODE_SETTINGS)
                .addListenerForSingleValueEvent(new ValueEventListener() {

                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        callback.onSuccess(snapshot);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        callback.onFailure();
                    }
                });
    }

    /*
     * Update a single setting value by key
     */
    public void updateSingleSetting(@NonNull String settingKeyName,
                                    boolean settingValue,
                                    @NonNull SettingsOperationCallback callback) {

        if (currentUserId == null) {
            callback.onFailure();
            return;
        }

        rootDatabaseReference
                .child(FirebaseHelper.NODE_USERS)
                .child(currentUserId)
                .child(FirebaseHelper.NODE_SETTINGS)
                .child(settingKeyName)
                .setValue(settingValue)
                .addOnSuccessListener(unused -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onFailure());
    }

    /*
     * Bulk update multiple settings using a map
     */
    public void updateMultipleSettings(@NonNull List<SettingItem> settingItemList,
                                       @NonNull SettingsOperationCallback callback) {

        if (currentUserId == null) {
            callback.onFailure();
            return;
        }

        HashMap<String, Object> settingsUpdateMap = new HashMap<>();

        for (SettingItem item : settingItemList) {
            if (item.getFirebaseKeyName() != null) {
                settingsUpdateMap.put(item.getFirebaseKeyName(), item.isEnabled());
            }
        }

        rootDatabaseReference
                .child(FirebaseHelper.NODE_USERS)
                .child(currentUserId)
                .child(FirebaseHelper.NODE_SETTINGS)
                .updateChildren(settingsUpdateMap)
                .addOnSuccessListener(unused -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onFailure());
    }
}
