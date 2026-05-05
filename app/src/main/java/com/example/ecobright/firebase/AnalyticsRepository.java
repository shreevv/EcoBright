package com.example.ecobright.firebase;

import androidx.annotation.NonNull;

import com.example.ecobright.R;
import com.example.ecobright.models.AnalyticsItem;
import com.example.ecobright.models.FocusSession;
import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.List;

/*
 * AnalyticsRepository prepares analytics data
 * using focus sessions stored in Firebase.
 *
 * Converts raw session data → AnalyticsItem list.
 */
public class AnalyticsRepository {

    private final DatabaseReference rootDatabaseReference;
    private final String currentUserId;

    public interface AnalyticsCallback {
        void onSuccess(List<AnalyticsItem> analyticsItemList, int totalFocusMinutes);
        void onFailure();
    }

    public AnalyticsRepository() {
        rootDatabaseReference = FirebaseHelper.getFirebaseDatabaseRootReference();
        currentUserId = FirebaseHelper.getCurrentUserId();
    }

    /*
     * Load analytics data from focus sessions
     */
    public void loadAnalyticsData(@NonNull AnalyticsCallback callback) {

        if (currentUserId == null) {
            callback.onFailure();
            return;
        }

        rootDatabaseReference
                .child(FirebaseHelper.NODE_USERS)
                .child(currentUserId)
                .child(FirebaseHelper.NODE_FOCUS_SESSIONS)
                .addListenerForSingleValueEvent(new ValueEventListener() {

                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {

                        List<AnalyticsItem> analyticsItemList = new ArrayList<>();

                        int totalFocusMinutes = 0;

                        for (DataSnapshot sessionSnapshot : snapshot.getChildren()) {

                            FocusSession sessionObject =
                                    sessionSnapshot.getValue(FocusSession.class);

                            if (sessionObject != null) {

                                totalFocusMinutes += sessionObject.getDurationMinutes();

                                AnalyticsItem analyticsItem = new AnalyticsItem(
                                        FirebaseHelper.ANALYTICS_SESSION_LABEL,
                                        sessionObject.getDurationMinutes(),
                                        R.drawable.pie_chart,
                                        true
                                );

                                analyticsItemList.add(analyticsItem);
                            }
                        }

                        callback.onSuccess(analyticsItemList, totalFocusMinutes);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        callback.onFailure();
                    }
                });
    }
}
