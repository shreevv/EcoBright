package com.example.ecobright;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.ecobright.adapters.AnalyticsAdapter;
import com.example.ecobright.models.AnalyticsItem;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class AnalyticsActivity extends AppCompatActivity {

    private static final String NODE_USERS = "users";
    private static final String NODE_FOCUS_SESSIONS = "focusSessions";
    private static final String NODE_TASKS = "tasks";
    private static final String FIELD_DURATION_MINUTES = "durationMinutes";
    private static final String FIELD_DURATION_MINUTES_LEGACY = "duration_minutes";
    private static final String FIELD_FOCUSED_MINUTES = "focusedMinutes";
    private static final String FIELD_FOCUS_MINUTES = "focusMinutes";
    private static final String FIELD_AVG_LUX = "avgLux";
    private static final String FIELD_AVG_NOISE = "avgNoise";
    private static final String FIELD_FOCUS_SCORE = "focusScore";
    private static final String FIELD_FOCUS_SCORE_LEGACY = "focus_score";
    private static final String FIELD_DATE = "date";
    private static final String FIELD_COMPLETED_AT = "completedAt";
    private static final String FIELD_TIMESTAMP = "timestamp";
    private static final String FIELD_COMPLETED = "completed";
    private static final String FIELD_IS_COMPLETED = "isCompleted";
    private static final String PREFS_FOCUS = "eco_bright_focus_prefs";
    private static final String PREF_TOTAL_FOCUS_MINUTES = "total_focus_minutes";
    private static final String PREF_TODAY_FOCUS_MINUTES = "today_focus_minutes";
    private static final String PREF_TODAY_FOCUS_DATE = "today_focus_date";

    private TextView textViewTotalFocus;
    private TextView textViewFocusGrowth;
    private TextView textViewLuxValue;
    private TextView textViewNoiseValue;
    private TextView textViewBestDayValue;
    private TextView textViewCompletedTasksValue;
    private TextView textViewAverageSessionValue;
    private TextView textViewAverageFocusScoreValue;
    private TextView textViewTodayFocusScoreValue;
    private TextView textViewWeeklyFocusScoreValue;
    private ListView listViewAnalytics;

    private final List<AnalyticsItem> analyticsItems = new ArrayList<>();
    private AnalyticsAdapter analyticsAdapter;
    private DatabaseReference firebaseDatabaseReference;
    private SharedPreferences sharedPreferences;
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_analytics);

        initializeFirebase();
        sharedPreferences = getSharedPreferences(PREFS_FOCUS, MODE_PRIVATE);
        initializeViews();
        initializeList();
        loadAnalyticsData();
    }

    private void initializeFirebase() {
        firebaseDatabaseReference = FirebaseDatabase.getInstance().getReference();
        FirebaseUser currentFirebaseUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentFirebaseUser != null) {
            currentUserId = currentFirebaseUser.getUid();
        }
    }

    private void initializeViews() {
        textViewTotalFocus = findViewById(R.id.tv_total_focus_value);
        textViewFocusGrowth = findViewById(R.id.tv_focus_growth_value);
        textViewLuxValue = findViewById(R.id.tv_lux_value);
        textViewNoiseValue = findViewById(R.id.tv_noise_value);
        textViewBestDayValue = findViewById(R.id.tv_best_day_value);
        textViewCompletedTasksValue = findViewById(R.id.tv_completed_tasks_value);
        textViewAverageSessionValue = findViewById(R.id.tv_average_session_value);
        textViewAverageFocusScoreValue = findViewById(R.id.tv_average_focus_score_value);
        textViewTodayFocusScoreValue = findViewById(R.id.tv_today_focus_score_value);
        textViewWeeklyFocusScoreValue = findViewById(R.id.tv_weekly_focus_score_value);
        listViewAnalytics = findViewById(R.id.list_analytics);
    }

    private void initializeList() {
        analyticsAdapter = new AnalyticsAdapter(this, analyticsItems);
        listViewAnalytics.setAdapter(analyticsAdapter);
        listViewAnalytics.setNestedScrollingEnabled(false);
    }

    private void loadAnalyticsData() {
        if (currentUserId == null) {
            renderSharedPreferencesFallback();
            return;
        }

        firebaseDatabaseReference
                .child(NODE_USERS)
                .child(currentUserId)
                .child(NODE_FOCUS_SESSIONS)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (!snapshot.exists()) {
                            renderSharedPreferencesFallback();
                            return;
                        }

                        int totalFocusMinutes = 0;
                        int todayFocusMinutes = 0;
                        float totalLux = 0f;
                        float totalNoise = 0f;
                        int luxCount = 0;
                        int noiseCount = 0;
                        int sessionCount = 0;
                        int[] weekdayTotals = new int[7];
                        int totalFocusScore = 0;
                        int focusScoreCount = 0;
                        int todayFocusScore = 0;
                        int todayFocusScoreCount = 0;
                        int weeklyFocusScore = 0;
                        int weeklyFocusScoreCount = 0;
                        long startOfToday = getStartOfDay(System.currentTimeMillis());
                        long startOfWeek = getStartOfCurrentWeek();
                        long endOfWeek = startOfWeek + 7L * 24L * 60L * 60L * 1000L;

                        for (DataSnapshot sessionSnapshot : snapshot.getChildren()) {
                            int duration = readDurationMinutes(sessionSnapshot);
                            if (duration <= 0) {
                                continue;
                            }

                            long sessionTimestamp = readSessionTimestamp(sessionSnapshot);
                            totalFocusMinutes += duration;
                            sessionCount++;

                            if (sessionTimestamp >= startOfToday) {
                                todayFocusMinutes += duration;
                            }

                            int focusScore = readFocusScore(sessionSnapshot);
                            if (focusScore > 0) {
                                totalFocusScore += focusScore;
                                focusScoreCount++;
                                if (sessionTimestamp >= startOfToday) {
                                    todayFocusScore += focusScore;
                                    todayFocusScoreCount++;
                                }
                                if (sessionTimestamp >= startOfWeek && sessionTimestamp < endOfWeek) {
                                    weeklyFocusScore += focusScore;
                                    weeklyFocusScoreCount++;
                                }
                            }

                            Float avgLux = readFloatField(sessionSnapshot, FIELD_AVG_LUX);
                            Float avgNoise = readFloatField(sessionSnapshot, FIELD_AVG_NOISE);
                            if (avgLux != null) {
                                totalLux += avgLux;
                                luxCount++;
                            }
                            if (avgNoise != null) {
                                totalNoise += avgNoise;
                                noiseCount++;
                            }

                            int index = getMondayFirstIndex(sessionTimestamp);
                            if (sessionTimestamp >= startOfWeek && sessionTimestamp < endOfWeek && index >= 0) {
                                weekdayTotals[index] += duration;
                            }
                        }

                        loadCompletedTasksThenRender(
                                totalFocusMinutes,
                                todayFocusMinutes,
                                totalLux,
                                totalNoise,
                                luxCount,
                                noiseCount,
                                sessionCount,
                                weekdayTotals,
                                totalFocusScore,
                                focusScoreCount,
                                todayFocusScore,
                                todayFocusScoreCount,
                                weeklyFocusScore,
                                weeklyFocusScoreCount
                        );
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(AnalyticsActivity.this, getString(R.string.analytics_load_failed), Toast.LENGTH_SHORT).show();
                        renderSharedPreferencesFallback();
                    }
                });
    }

    private void renderSharedPreferencesFallback() {
        resetTodayFocusIfNeeded();
        int totalFocusMinutes = sharedPreferences.getInt(PREF_TOTAL_FOCUS_MINUTES, 0);
        int todayFocusMinutes = sharedPreferences.getInt(PREF_TODAY_FOCUS_MINUTES, 0);
        int[] weekdayTotals = new int[7];
        int todayIndex = getMondayFirstIndex(System.currentTimeMillis());
        if (todayIndex >= 0) {
            weekdayTotals[todayIndex] = todayFocusMinutes;
        }
        renderAnalytics(totalFocusMinutes, todayFocusMinutes, 0f, 0f, 0, 0, totalFocusMinutes > 0 ? 1 : 0, weekdayTotals, 0, 0, 0, 0, 0, 0, 0);
    }

    private void loadCompletedTasksThenRender(int totalFocusMinutes,
                                              int todayFocusMinutes,
                                              float totalLux,
                                              float totalNoise,
                                              int luxCount,
                                              int noiseCount,
                                              int sessionCount,
                                              int[] weekdayTotals,
                                              int totalFocusScore,
                                              int focusScoreCount,
                                              int todayFocusScore,
                                              int todayFocusScoreCount,
                                              int weeklyFocusScore,
                                              int weeklyFocusScoreCount) {
        if (currentUserId == null) {
            renderAnalytics(totalFocusMinutes, todayFocusMinutes, totalLux, totalNoise, luxCount, noiseCount, sessionCount, weekdayTotals, totalFocusScore, focusScoreCount, todayFocusScore, todayFocusScoreCount, weeklyFocusScore, weeklyFocusScoreCount, 0);
            return;
        }

        firebaseDatabaseReference
                .child(NODE_USERS)
                .child(currentUserId)
                .child(NODE_TASKS)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        int completedTasks = 0;
                        for (DataSnapshot taskSnapshot : snapshot.getChildren()) {
                            Boolean completed = taskSnapshot.child(FIELD_COMPLETED).getValue(Boolean.class);
                            if (completed == null) {
                                completed = taskSnapshot.child(FIELD_IS_COMPLETED).getValue(Boolean.class);
                            }
                            if (Boolean.TRUE.equals(completed)) {
                                completedTasks++;
                            }
                        }
                        renderAnalytics(totalFocusMinutes, todayFocusMinutes, totalLux, totalNoise, luxCount, noiseCount, sessionCount, weekdayTotals, totalFocusScore, focusScoreCount, todayFocusScore, todayFocusScoreCount, weeklyFocusScore, weeklyFocusScoreCount, completedTasks);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        renderAnalytics(totalFocusMinutes, todayFocusMinutes, totalLux, totalNoise, luxCount, noiseCount, sessionCount, weekdayTotals, totalFocusScore, focusScoreCount, todayFocusScore, todayFocusScoreCount, weeklyFocusScore, weeklyFocusScoreCount, 0);
                    }
                });
    }

    private void renderAnalytics(int totalFocusMinutes,
                                 int todayFocusMinutes,
                                 float totalLux,
                                 float totalNoise,
                                 int luxCount,
                                 int noiseCount,
                                 int sessionCount,
                                 int[] weekdayTotals,
                                 int totalFocusScore,
                                 int focusScoreCount,
                                 int todayFocusScore,
                                 int todayFocusScoreCount,
                                 int weeklyFocusScore,
                                 int weeklyFocusScoreCount,
                                 int completedTasks) {
        textViewTotalFocus.setText(getString(R.string.analytics_total_format, totalFocusMinutes));
        if (sessionCount == 0) {
            textViewFocusGrowth.setText(getString(R.string.analytics_empty_message));
        } else {
            textViewFocusGrowth.setText(getString(R.string.analytics_today_summary_format, todayFocusMinutes, sessionCount));
        }
        textViewLuxValue.setText(String.format(Locale.getDefault(), getString(R.string.analytics_decimal_format), luxCount > 0 ? totalLux / luxCount : 0f));
        textViewNoiseValue.setText(String.format(Locale.getDefault(), getString(R.string.analytics_decimal_format), noiseCount > 0 ? totalNoise / noiseCount : 0f));
        textViewCompletedTasksValue.setText(getString(R.string.analytics_tasks_completed_format, completedTasks));
        textViewAverageSessionValue.setText(getString(
                sessionCount > 0 ? R.string.analytics_average_session_format : R.string.analytics_average_session_dummy,
                sessionCount > 0 ? Math.max(totalFocusMinutes / sessionCount, 1) : 34
        ));
        textViewBestDayValue.setText(getBestFocusDay(weekdayTotals));
        setTextSafely(textViewAverageFocusScoreValue, getString(
                R.string.analytics_average_focus_score_format,
                focusScoreCount > 0 ? totalFocusScore / focusScoreCount : 78
        ));
        setTextSafely(textViewTodayFocusScoreValue, getString(
                R.string.analytics_today_focus_score_format,
                todayFocusScoreCount > 0 ? todayFocusScore / todayFocusScoreCount : 78
        ));
        setTextSafely(textViewWeeklyFocusScoreValue, getString(
                R.string.analytics_weekly_focus_score_format,
                weeklyFocusScoreCount > 0 ? weeklyFocusScore / weeklyFocusScoreCount : 78
        ));

        analyticsItems.clear();
        int[] titleRes = new int[]{
                R.string.day_monday,
                R.string.day_tuesday,
                R.string.day_wednesday,
                R.string.day_thursday,
                R.string.day_friday,
                R.string.day_saturday,
                R.string.day_sunday
        };
        int[] iconRes = new int[]{
                R.drawable.trending_up,
                R.drawable.bar_chart,
                R.drawable.pie_chart,
                R.drawable.trending_up,
                R.drawable.bar_chart,
                R.drawable.pie_chart,
                R.drawable.trending_up
        };

        for (int index = 0; index < weekdayTotals.length; index++) {
            analyticsItems.add(new AnalyticsItem(
                    getString(titleRes[index]),
                    weekdayTotals[index],
                    iconRes[index],
                    weekdayTotals[index] > 0
            ));
        }

        analyticsAdapter.notifyDataSetChanged();
        updateListViewHeight();
    }

    private void setTextSafely(TextView textView, String value) {
        if (textView != null) {
            textView.setText(value);
        }
    }

    private void updateListViewHeight() {
        ListAdapter adapter = listViewAnalytics.getAdapter();
        if (adapter == null) {
            return;
        }

        int totalHeight = listViewAnalytics.getPaddingTop() + listViewAnalytics.getPaddingBottom();
        int widthSpec = View.MeasureSpec.makeMeasureSpec(listViewAnalytics.getWidth(), View.MeasureSpec.AT_MOST);
        for (int index = 0; index < adapter.getCount(); index++) {
            View item = adapter.getView(index, null, listViewAnalytics);
            item.measure(widthSpec, View.MeasureSpec.UNSPECIFIED);
            totalHeight += item.getMeasuredHeight();
        }
        totalHeight += listViewAnalytics.getDividerHeight() * Math.max(adapter.getCount() - 1, 0);
        ViewGroup.LayoutParams params = listViewAnalytics.getLayoutParams();
        params.height = totalHeight;
        listViewAnalytics.setLayoutParams(params);
    }

    private String getBestFocusDay(int[] weekdayTotals) {
        int bestIndex = 0;
        int bestMinutes = 0;
        for (int index = 0; index < weekdayTotals.length; index++) {
            if (weekdayTotals[index] > bestMinutes) {
                bestMinutes = weekdayTotals[index];
                bestIndex = index;
            }
        }
        if (bestMinutes <= 0) {
            return getString(R.string.analytics_no_best_day);
        }
        int[] titleRes = new int[]{
                R.string.day_monday,
                R.string.day_tuesday,
                R.string.day_wednesday,
                R.string.day_thursday,
                R.string.day_friday,
                R.string.day_saturday,
                R.string.day_sunday
        };
        return getString(R.string.analytics_best_day_format, getString(titleRes[bestIndex]), bestMinutes);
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

    private int readFocusScore(DataSnapshot snapshot) {
        int value = readIntField(snapshot, FIELD_FOCUS_SCORE);
        if (value <= 0) {
            value = readIntField(snapshot, FIELD_FOCUS_SCORE_LEGACY);
        }
        return Math.max(0, Math.min(100, value));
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

    private Float readFloatField(DataSnapshot snapshot, String fieldName) {
        Object value = snapshot.child(fieldName).getValue();
        if (value instanceof Number) {
            return ((Number) value).floatValue();
        }
        if (value instanceof String) {
            try {
                return Float.parseFloat((String) value);
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }

    private void resetTodayFocusIfNeeded() {
        long todayStart = getStartOfDay(System.currentTimeMillis());
        long storedDay = sharedPreferences.getLong(PREF_TODAY_FOCUS_DATE, 0L);
        if (storedDay != todayStart) {
            sharedPreferences.edit()
                    .putLong(PREF_TODAY_FOCUS_DATE, todayStart)
                    .putInt(PREF_TODAY_FOCUS_MINUTES, 0)
                    .apply();
        }
    }

    private int getMondayFirstIndex(long timestamp) {
        if (timestamp <= 0L) {
            return -1;
        }

        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(timestamp);
        int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK);
        switch (dayOfWeek) {
            case Calendar.MONDAY:
                return 0;
            case Calendar.TUESDAY:
                return 1;
            case Calendar.WEDNESDAY:
                return 2;
            case Calendar.THURSDAY:
                return 3;
            case Calendar.FRIDAY:
                return 4;
            case Calendar.SATURDAY:
                return 5;
            case Calendar.SUNDAY:
                return 6;
            default:
                return -1;
        }
    }

    private long getStartOfDay(long timestamp) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(timestamp);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTimeInMillis();
    }

    private long getStartOfCurrentWeek() {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(getStartOfDay(System.currentTimeMillis()));
        while (calendar.get(Calendar.DAY_OF_WEEK) != Calendar.MONDAY) {
            calendar.add(Calendar.DAY_OF_MONTH, -1);
        }
        return calendar.getTimeInMillis();
    }

    @Override
    protected void onResume() {
        super.onResume();
        BottomNavHelper.setupBottomNav(this, R.id.nav_analytics_item);
    }
}
