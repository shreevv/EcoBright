package com.example.ecobright;

import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.ecobright.adapters.AchievementAdapter;
import com.example.ecobright.models.Achievement;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AchievementActivity extends AppCompatActivity {

    private static final String NODE_USERS = "users";
    private static final String NODE_ACHIEVEMENTS = "achievements";
    private static final String NODE_FOCUS_SESSIONS = "focusSessions";
    private static final String NODE_TASKS = "tasks";
    private static final String NODE_ENVIRONMENT_LOGS = "environmentLogs";
    private static final String FIELD_DURATION_MINUTES = "durationMinutes";
    private static final String FIELD_DURATION_MINUTES_LEGACY = "duration_minutes";
    private static final String FIELD_FOCUSED_MINUTES = "focusedMinutes";
    private static final String FIELD_FOCUS_MINUTES = "focusMinutes";
    private static final String FIELD_DATE = "date";
    private static final String FIELD_COMPLETED_AT = "completedAt";
    private static final String FIELD_TIMESTAMP = "timestamp";

    private ListView listViewAchievements;
    private final List<Achievement> achievementList = new ArrayList<>();
    private AchievementAdapter achievementAdapter;
    private DatabaseReference firebaseDatabaseReference;
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_achievement);

        listViewAchievements = findViewById(R.id.list_achievements);
        achievementAdapter = new AchievementAdapter(this, achievementList);
        listViewAchievements.setAdapter(achievementAdapter);

        firebaseDatabaseReference = FirebaseDatabase.getInstance().getReference();
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            currentUserId = currentUser.getUid();
        }

        loadAchievements();
    }

    private void loadAchievements() {
        if (currentUserId == null) {
            Toast.makeText(this, getString(R.string.login_required_message), Toast.LENGTH_SHORT).show();
            return;
        }

        firebaseDatabaseReference.child(NODE_USERS).child(currentUserId).child(NODE_FOCUS_SESSIONS)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot focusSnapshot) {
                        int totalFocusMinutes = 0;
                        Set<Long> activeDays = new HashSet<>();
                        for (DataSnapshot snapshot : focusSnapshot.getChildren()) {
                            int duration = readDurationMinutes(snapshot);
                            long date = readSessionTimestamp(snapshot);
                            totalFocusMinutes += duration;
                            if (date > 0L && duration > 0) {
                                activeDays.add(getDayStart(date));
                            }
                        }

                        loadTaskAchievements(totalFocusMinutes, activeDays.size());
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(AchievementActivity.this, getString(R.string.achievement_load_failed_message), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void loadTaskAchievements(int totalFocusMinutes, int activeDayCount) {
        firebaseDatabaseReference.child(NODE_USERS).child(currentUserId).child(NODE_TASKS)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot taskSnapshot) {
                        int completedTasks = 0;
                        for (DataSnapshot snapshot : taskSnapshot.getChildren()) {
                            Boolean completed = snapshot.child("isCompleted").getValue(Boolean.class);
                            if (completed == null) {
                                completed = snapshot.child("completed").getValue(Boolean.class);
                            }
                            if (Boolean.TRUE.equals(completed)) {
                                completedTasks++;
                            }
                        }

                        loadEnvironmentLogAchievements(totalFocusMinutes, completedTasks, activeDayCount);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(AchievementActivity.this, getString(R.string.achievement_load_failed_message), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void loadEnvironmentLogAchievements(int totalFocusMinutes, int completedTasks, int activeDayCount) {
        firebaseDatabaseReference.child(NODE_USERS).child(currentUserId).child(NODE_ENVIRONMENT_LOGS)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        buildAchievements(totalFocusMinutes, completedTasks, activeDayCount, (int) snapshot.getChildrenCount());
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        buildAchievements(totalFocusMinutes, completedTasks, activeDayCount, 0);
                    }
                });
    }

    private void buildAchievements(int totalFocusMinutes, int completedTasks, int activeDayCount, int environmentLogs) {
        achievementList.clear();
        achievementList.add(createAchievement(
                "task_starter",
                getString(R.string.achievement_task_starter),
                getString(R.string.achievement_task_starter_description, Math.min(completedTasks, 5)),
                R.drawable.check_circle,
                completedTasks >= 5,
                Math.min(completedTasks, 5),
                5
        ));
        achievementList.add(createAchievement(
                "deep_worker",
                getString(R.string.achievement_deep_worker),
                getString(R.string.achievement_deep_worker_description, Math.min(totalFocusMinutes, 120)),
                R.drawable.timer,
                totalFocusMinutes >= 120,
                Math.min(totalFocusMinutes, 120),
                120
        ));
        achievementList.add(createAchievement(
                "focus_master",
                getString(R.string.achievement_focus_master),
                getString(R.string.achievement_focus_master_description, Math.min(totalFocusMinutes, 300)),
                R.drawable.workspace_premium,
                totalFocusMinutes >= 300,
                Math.min(totalFocusMinutes, 300),
                300
        ));
        achievementList.add(createAchievement(
                "consistency_builder",
                getString(R.string.achievement_consistency_builder),
                getString(R.string.achievement_consistency_builder_description, Math.min(activeDayCount, 3)),
                R.drawable.calendar_today,
                activeDayCount >= 3,
                Math.min(activeDayCount, 3),
                3
        ));
        achievementList.add(createAchievement(
                "environment_learner",
                getString(R.string.achievement_environment_learner),
                getString(R.string.achievement_environment_learner_description, Math.min(environmentLogs, 5)),
                R.drawable.lightbulb,
                environmentLogs >= 5,
                Math.min(environmentLogs, 5),
                5
        ));

        achievementAdapter.notifyDataSetChanged();
        persistAchievements();
    }

    private Achievement createAchievement(String id,
                                          String title,
                                          String description,
                                          int icon,
                                          boolean completed,
                                          int progress,
                                          int target) {
        Achievement achievement = new Achievement();
        achievement.setAchievementId(id);
        achievement.setTitle(title);
        achievement.setDescription(description);
        achievement.setIconResourceId(icon);
        achievement.setCompleted(completed);
        achievement.setProgressValue(progress);
        achievement.setTargetValue(target);
        achievement.setAchievedAtTimestamp(System.currentTimeMillis());
        return achievement;
    }

    private int readDurationMinutes(DataSnapshot snapshot) {
        int value = readIntField(snapshot, FIELD_DURATION_MINUTES);
        if (value <= 0) {
            value = readIntField(snapshot, FIELD_DURATION_MINUTES_LEGACY);
        }
        if (value <= 0) {
            value = readIntField(snapshot, FIELD_FOCUSED_MINUTES);
        }
        if (value <= 0) {
            value = readIntField(snapshot, FIELD_FOCUS_MINUTES);
        }
        return Math.max(value, 0);
    }

    private long readSessionTimestamp(DataSnapshot snapshot) {
        long value = readLongField(snapshot, FIELD_COMPLETED_AT);
        if (value <= 0L) {
            value = readLongField(snapshot, FIELD_TIMESTAMP);
        }
        if (value <= 0L) {
            value = readLongField(snapshot, FIELD_DATE);
        }
        return value;
    }

    private int readIntField(DataSnapshot snapshot, String fieldName) {
        Object value = snapshot.child(fieldName).getValue();
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        if (value instanceof String) {
            try {
                return Integer.parseInt((String) value);
            } catch (NumberFormatException ignored) {
                return 0;
            }
        }
        return 0;
    }

    private long readLongField(DataSnapshot snapshot, String fieldName) {
        Object value = snapshot.child(fieldName).getValue();
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        if (value instanceof String) {
            try {
                return Long.parseLong((String) value);
            } catch (NumberFormatException ignored) {
                return 0L;
            }
        }
        return 0L;
    }

    private void persistAchievements() {
        for (Achievement achievement : achievementList) {
            firebaseDatabaseReference
                    .child(NODE_USERS)
                    .child(currentUserId)
                    .child(NODE_ACHIEVEMENTS)
                    .child(achievement.getAchievementId())
                    .setValue(achievement);
        }
    }

    private long getDayStart(long timestamp) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(timestamp);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTimeInMillis();
    }

    @Override
    protected void onResume() {
        super.onResume();
        BottomNavHelper.setupBottomNav(this, View.NO_ID);
    }
}
