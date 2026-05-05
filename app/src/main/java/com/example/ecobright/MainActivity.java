package com.example.ecobright;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.ecobright.auth.LoginActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final String NODE_USERS = "users";
    private static final String NODE_FOCUS_SESSIONS = "focusSessions";
    private static final String NODE_PROFILE = "profile";
    private static final String NODE_SETTINGS = "settings";
    private static final String NODE_TASKS = "tasks";
    private static final String FIELD_DATE = "date";
    private static final String FIELD_DURATION_MINUTES = "durationMinutes";
    private static final String FIELD_DURATION_MINUTES_LEGACY = "duration_minutes";
    private static final String FIELD_FOCUSED_MINUTES = "focusedMinutes";
    private static final String FIELD_FOCUS_MINUTES = "focusMinutes";
    private static final String FIELD_FOCUS_SCORE = "focusScore";
    private static final String FIELD_COMPLETED_AT = "completedAt";
    private static final String FIELD_TIMESTAMP = "timestamp";
    private static final String FIELD_NAME = "name";
    private static final String FIELD_ZEN_MODE = "zenMode";
    private static final String FIELD_IS_COMPLETED = "isCompleted";
    private static final String FIELD_COMPLETED = "completed";
    private static final String PREFS_FOCUS = "eco_bright_focus_prefs";
    private static final String PREF_TOTAL_FOCUS_MINUTES = "total_focus_minutes";
    private static final String PREF_TODAY_FOCUS_MINUTES = "today_focus_minutes";
    private static final String PREF_TODAY_FOCUS_DATE = "today_focus_date";
    private static final String PREF_ACTIVE_TASK_TITLE = "active_task_title";
    private static final String PREF_ACTIVE_TASK_REMAINING_MILLIS = "active_task_remaining_millis";
    private static final String PREF_ACTIVE_TASK_IS_RUNNING = "active_task_is_running";
    private static final String PREF_SELECTED_SOUND_KEY = "selected_sound_key";
    private static final String PREF_SELECTED_SOUND_NAME = "selected_sound_name";
    private static final String EXTRA_QUICK_START = "quick_start";
    private static final String EXTRA_DURATION = "duration";

    private FirebaseUser currentlyLoggedInUser;
    private DatabaseReference firebaseDatabaseReference;
    private SharedPreferences sharedPreferences;

    private TextView textViewActiveTask;
    private TextView textViewResumeSummary;
    private TextView textViewTodayFocusMinutes;
    private TextView textViewTodayFocusScore;
    private TextView textViewHeader;
    private TextView textViewZenStatus;
    private TextView textViewFocusProgress;
    private TextView textViewTaskProgress;
    private ProgressBar progressBarFocus;
    private ProgressBar progressBarTasks;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initializeFirebase();
        sharedPreferences = getSharedPreferences(PREFS_FOCUS, MODE_PRIVATE);
        StudyZoneHelper.ensureDemoModeDefault(sharedPreferences);
        initializeViews();
        setupMainDashboardNavigation();
        BottomNavHelper.setupBottomNav(this, R.id.nav_home_item);
        bindLeaderboardNavigation();
        checkUserLoginStatus();

        if (currentlyLoggedInUser != null) {
            loadDashboardSummary();
        } else {
            loadLocalDashboardSummary();
        }
    }

    private void initializeFirebase() {
        currentlyLoggedInUser = FirebaseAuth.getInstance().getCurrentUser();
        firebaseDatabaseReference = FirebaseDatabase.getInstance().getReference();
    }

    private void checkUserLoginStatus() {
        if (currentlyLoggedInUser == null) {
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
        }
    }

    private void initializeViews() {
        textViewActiveTask = findViewById(R.id.tv_main_active_task);
        textViewResumeSummary = findViewById(R.id.tv_main_resume_summary);
        textViewTodayFocusMinutes = findViewById(R.id.tv_main_today_focus_minutes);
        textViewTodayFocusScore = findViewById(R.id.tv_main_today_focus_score);
        textViewHeader = findViewById(R.id.main_top_header);
        textViewZenStatus = findViewById(R.id.tv_main_zen_status);
        textViewFocusProgress = findViewById(R.id.tv_main_focus_progress);
        textViewTaskProgress = findViewById(R.id.tv_main_task_progress);
        progressBarFocus = findViewById(R.id.progress_main_focus);
        progressBarTasks = findViewById(R.id.progress_main_tasks);
    }

    private void setupMainDashboardNavigation() {
        bindOpenActivity(R.id.card_main_resume_focus, FocusSessionActivity.class);
        bindOpenActivity(R.id.card_main_today_focus, AnalyticsActivity.class);
        bindOpenActivity(R.id.card_main_focus_score_today, AnalyticsActivity.class);
        bindOpenActivity(R.id.card_main_achievement, AchievementActivity.class);
        bindOpenActivity(R.id.action_main_start_focus, FocusSessionActivity.class);
        bindOpenActivity(R.id.action_main_add_task, AddTaskActivity.class);
        bindOpenActivity(R.id.action_main_view_analytics, AnalyticsActivity.class);
        View quickStartButton = findViewById(R.id.btn_main_quick_start_focus);
        if (quickStartButton != null) {
            quickStartButton.setOnClickListener(view -> startQuickFocusSession());
        }
        View quickStartCard = findViewById(R.id.card_main_quick_start);
        if (quickStartCard != null) {
            quickStartCard.setOnClickListener(view -> startQuickFocusSession());
        }
    }

    private void bindLeaderboardNavigation() {
        View leaderboardNavigationItem = findViewById(R.id.nav_leaderboard_item);
        if (leaderboardNavigationItem != null) {
            leaderboardNavigationItem.setOnClickListener(view ->
                    startActivity(new Intent(MainActivity.this, LeaderboardActivity.class)));
        }
    }

    private void startQuickFocusSession() {
        Intent intent = new Intent(MainActivity.this, FocusSessionActivity.class);
        intent.putExtra(EXTRA_QUICK_START, true);
        intent.putExtra(EXTRA_DURATION, 25);
        startActivity(intent);
    }

    private void bindOpenActivity(int viewId, Class<?> activityClassName) {
        View clickableView = findViewById(viewId);
        if (clickableView != null) {
            clickableView.setOnClickListener(view -> startActivity(new Intent(MainActivity.this, activityClassName)));
        }
    }

    private void loadDashboardSummary() {
        loadActiveTaskSummary();
        loadWelcomeText();
        loadZenModeSummary();
        loadTodayFocusMinutes();
        loadTodayFocusScore();
        loadAchievementPreview();
    }

    private void loadLocalDashboardSummary() {
        loadActiveTaskSummary();
        loadZenModeSummary();
        loadTodayFocusFromPreferences();
        renderTodayFocusScore(78);
        renderAchievementPreview(sharedPreferences.getInt(PREF_TOTAL_FOCUS_MINUTES, 0), 0);
    }

    private void loadWelcomeText() {
        if (textViewHeader != null) {
            textViewHeader.setText(getString(R.string.app_name));
        }
    }

    private void loadZenModeSummary() {
        if (textViewZenStatus == null) {
            return;
        }
        if (StudyZoneHelper.isDemoAlwaysInStudyZone(sharedPreferences)) {
            textViewZenStatus.setText(getString(R.string.study_zone_active_college));
            return;
        }
        if (currentlyLoggedInUser == null) {
            textViewZenStatus.setText(getString(R.string.main_environment_summary));
            return;
        }

        firebaseDatabaseReference.child(NODE_USERS)
                .child(currentlyLoggedInUser.getUid())
                .child(NODE_SETTINGS)
                .child(FIELD_ZEN_MODE)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        Boolean zenMode = snapshot.getValue(Boolean.class);
                        textViewZenStatus.setText(getString(Boolean.TRUE.equals(zenMode)
                                ? R.string.main_zen_status_active
                                : R.string.main_environment_summary));
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        textViewZenStatus.setText(getString(R.string.main_environment_summary));
                    }
                });
    }

    private void loadActiveTaskSummary() {
        String activeTaskTitle = sharedPreferences.getString(PREF_ACTIVE_TASK_TITLE, null);
        long remainingMillis = sharedPreferences.getLong(PREF_ACTIVE_TASK_REMAINING_MILLIS, 0L);
        boolean isRunning = sharedPreferences.getBoolean(PREF_ACTIVE_TASK_IS_RUNNING, false);

        if (TextUtils.isEmpty(activeTaskTitle) || remainingMillis <= 0L) {
            textViewActiveTask.setText(getString(R.string.main_no_active_session));
            textViewResumeSummary.setText(getString(R.string.main_resume_default_summary));
            return;
        }

        long minutes = remainingMillis / 60000L;
        long seconds = (remainingMillis / 1000L) % 60L;
        String stateText = isRunning
                ? getString(R.string.focus_session_running)
                : getString(R.string.focus_session_paused);

        textViewActiveTask.setText(activeTaskTitle);
        textViewResumeSummary.setText(getString(
                R.string.main_resume_summary_format,
                String.format(Locale.getDefault(), getString(R.string.timer_format), minutes, seconds),
                stateText
        ));
    }

    private void loadTodayFocusMinutes() {
        if (currentlyLoggedInUser == null) {
            loadTodayFocusFromPreferences();
            return;
        }

        long startOfDayMillis = getStartOfDayMillis();
        firebaseDatabaseReference.child(NODE_USERS)
                .child(currentlyLoggedInUser.getUid())
                .child(NODE_FOCUS_SESSIONS)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (!snapshot.exists()) {
                            loadTodayFocusFromPreferences();
                            return;
                        }

                        int totalMinutes = 0;
                        for (DataSnapshot sessionSnapshot : snapshot.getChildren()) {
                            long sessionDate = readSessionTimestamp(sessionSnapshot);
                            int sessionMinutes = readDurationMinutes(sessionSnapshot);
                            if (sessionDate >= startOfDayMillis && sessionMinutes > 0) {
                                totalMinutes += sessionMinutes;
                            }
                        }
                        textViewTodayFocusMinutes.setText(getString(R.string.analytics_total_format, totalMinutes));
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        loadTodayFocusFromPreferences();
                    }
                });
    }

    private void loadTodayFocusScore() {
        if (textViewTodayFocusScore == null) {
            return;
        }
        if (currentlyLoggedInUser == null) {
            renderTodayFocusScore(78);
            return;
        }

        long startOfDayMillis = getStartOfDayMillis();
        firebaseDatabaseReference.child(NODE_USERS)
                .child(currentlyLoggedInUser.getUid())
                .child(NODE_FOCUS_SESSIONS)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        int totalScore = 0;
                        int scoreCount = 0;
                        for (DataSnapshot sessionSnapshot : snapshot.getChildren()) {
                            long sessionDate = readSessionTimestamp(sessionSnapshot);
                            int score = readIntField(sessionSnapshot, FIELD_FOCUS_SCORE);
                            if (sessionDate >= startOfDayMillis && score > 0) {
                                totalScore += score;
                                scoreCount++;
                            }
                        }
                        renderTodayFocusScore(scoreCount > 0 ? totalScore / scoreCount : 78);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        renderTodayFocusScore(78);
                    }
                });
    }

    private void renderTodayFocusScore(int score) {
        if (textViewTodayFocusScore != null) {
            textViewTodayFocusScore.setText(getString(R.string.focus_score_value_format, Math.max(0, Math.min(100, score))));
        }
    }

    private void loadAchievementPreview() {
        if (currentlyLoggedInUser == null) {
            renderAchievementPreview(sharedPreferences.getInt(PREF_TOTAL_FOCUS_MINUTES, 0), 0);
            return;
        }

        firebaseDatabaseReference.child(NODE_USERS)
                .child(currentlyLoggedInUser.getUid())
                .child(NODE_FOCUS_SESSIONS)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        int totalFocusMinutes = 0;
                        for (DataSnapshot sessionSnapshot : snapshot.getChildren()) {
                            totalFocusMinutes += readDurationMinutes(sessionSnapshot);
                        }
                        if (!snapshot.exists()) {
                            totalFocusMinutes = sharedPreferences.getInt(PREF_TOTAL_FOCUS_MINUTES, 0);
                        }
                        loadCompletedTaskCount(totalFocusMinutes);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        renderAchievementPreview(sharedPreferences.getInt(PREF_TOTAL_FOCUS_MINUTES, 0), 0);
                    }
                });
    }

    private void loadCompletedTaskCount(int totalFocusMinutes) {
        firebaseDatabaseReference.child(NODE_USERS)
                .child(currentlyLoggedInUser.getUid())
                .child(NODE_TASKS)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        int completedTasks = 0;
                        for (DataSnapshot taskSnapshot : snapshot.getChildren()) {
                            Boolean completed = taskSnapshot.child(FIELD_IS_COMPLETED).getValue(Boolean.class);
                            if (completed == null) {
                                completed = taskSnapshot.child(FIELD_COMPLETED).getValue(Boolean.class);
                            }
                            if (Boolean.TRUE.equals(completed)) {
                                completedTasks++;
                            }
                        }
                        renderAchievementPreview(totalFocusMinutes, completedTasks);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        renderAchievementPreview(totalFocusMinutes, 0);
                    }
                });
    }

    private void renderAchievementPreview(int totalFocusMinutes, int completedTasks) {
        int cappedFocusMinutes = Math.min(totalFocusMinutes, 120);
        int cappedTasks = Math.min(completedTasks, 5);
        int focusPercent = Math.min((cappedFocusMinutes * 100) / 120, 100);
        int taskPercent = Math.min((cappedTasks * 100) / 5, 100);

        if (textViewFocusProgress != null) {
            textViewFocusProgress.setText(getString(
                    R.string.main_focus_progress_format,
                    cappedFocusMinutes,
                    focusPercent
            ));
        }
        if (textViewTaskProgress != null) {
            textViewTaskProgress.setText(getString(
                    R.string.main_task_progress_format,
                    cappedTasks,
                    5
            ));
        }
        if (progressBarFocus != null) {
            progressBarFocus.setProgress(focusPercent);
        }
        if (progressBarTasks != null) {
            progressBarTasks.setProgress(taskPercent);
        }
    }

    private void loadTodayFocusFromPreferences() {
        resetTodayFocusIfNeeded();
        int todayMinutes = sharedPreferences.getInt(PREF_TODAY_FOCUS_MINUTES, 0);
        textViewTodayFocusMinutes.setText(getString(R.string.analytics_total_format, todayMinutes));
    }

    private void resetTodayFocusIfNeeded() {
        long todayStart = getStartOfDayMillis();
        long storedDay = sharedPreferences.getLong(PREF_TODAY_FOCUS_DATE, 0L);
        if (storedDay != todayStart) {
            sharedPreferences.edit()
                    .putLong(PREF_TODAY_FOCUS_DATE, todayStart)
                    .putInt(PREF_TODAY_FOCUS_MINUTES, 0)
                    .apply();
        }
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

    private long getStartOfDayMillis() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTimeInMillis();
    }

    @Override
    protected void onResume() {
        super.onResume();
        BottomNavHelper.setupBottomNav(this, R.id.nav_home_item);
        bindLeaderboardNavigation();
        if (sharedPreferences != null) {
            loadActiveTaskSummary();
            loadZenModeSummary();
        }
        if (currentlyLoggedInUser != null) {
            loadTodayFocusMinutes();
            loadTodayFocusScore();
            loadAchievementPreview();
        } else if (sharedPreferences != null) {
            loadTodayFocusFromPreferences();
            renderTodayFocusScore(78);
        }
    }
}
