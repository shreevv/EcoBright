package com.example.ecobright;

import android.Manifest;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.ImageFormat;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.hardware.camera2.CameraCaptureSession;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraDevice;
import android.hardware.camera2.CameraManager;
import android.hardware.camera2.CaptureRequest;
import android.hardware.camera2.params.StreamConfigurationMap;
import android.location.Location;
import android.location.LocationManager;
import android.media.Image;
import android.media.ImageReader;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Size;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

public class FocusSessionActivity extends AppCompatActivity implements SensorEventListener {

    private static final int REQUEST_RECORD_AUDIO_PERMISSION = 4401;
    private static final int REQUEST_LOCATION_PERMISSION = 4402;
    private static final int REQUEST_CAMERA_PERMISSION = 4403;
    private static final int REQUEST_NOTIFICATIONS_PERMISSION = 4404;

    private static final String NODE_USERS = "users";
    private static final String NODE_SETTINGS = "settings";
    private static final String NODE_ACTIVE_FOCUS_SESSION = "activeFocusSession";
    private static final String NODE_ENVIRONMENT_LOGS = "environmentLogs";
    private static final String NODE_FOCUS_SESSIONS = "focusSessions";
    private static final String NODE_TASKS = "tasks";
    private static final String NODE_STATS = "stats";

    private static final String FIELD_TASK_ID = "taskId";
    private static final String FIELD_TASK_TITLE = "taskTitle";
    private static final String FIELD_TOTAL_MINUTES = "totalMinutes";
    private static final String FIELD_REMAINING_MILLIS = "remainingMillis";
    private static final String FIELD_IS_RUNNING = "isRunning";
    private static final String FIELD_STARTED_AT = "startedAt";
    private static final String FIELD_LAST_PAUSED_AT = "lastPausedAt";
    private static final String FIELD_SELECTED_SOUND_KEY = "selectedSoundKey";
    private static final String FIELD_SELECTED_SOUND_NAME = "selectedSoundName";
    private static final String FIELD_LUX = "lux";
    private static final String FIELD_NOISE_LEVEL = "noiseLevel";
    private static final String FIELD_LOCATION_NAME = "locationName";
    private static final String FIELD_TIMESTAMP = "timestamp";
    private static final String FIELD_DATE = "date";
    private static final String FIELD_DURATION_MINUTES = "durationMinutes";
    private static final String FIELD_COMPLETED_AT = "completedAt";
    private static final String FIELD_AVG_LUX = "avgLux";
    private static final String FIELD_AVG_NOISE = "avgNoise";
    private static final String FIELD_FOCUS_SCORE = "focusScore";
    private static final String FIELD_NAME = "name";
    private static final String FIELD_TITLE = "title";
    private static final String FIELD_COMPLETED_MINUTES = "completedMinutes";
    private static final String FIELD_FOCUSED_MINUTES = "focusedMinutes";
    private static final String FIELD_IS_COMPLETED = "isCompleted";
    private static final String FIELD_COMPLETED = "completed";
    private static final String FIELD_ZEN_MODE = "zenMode";
    private static final String FIELD_ZEN_MODE_ENABLED = "zenModeEnabled";
    private static final String FIELD_DEMO_ALWAYS_IN_STUDY_ZONE = "demoAlwaysInStudyZone";
    private static final String FIELD_LIGHT_LOW_THRESHOLD = "lightLowThreshold";
    private static final String FIELD_LIGHT_HIGH_THRESHOLD = "lightHighThreshold";
    private static final String FIELD_NOISE_THRESHOLD = "noiseThreshold";
    private static final String FIELD_STUDY_ZONE_RADIUS = "studyZoneRadius";
    private static final String FIELD_TOTAL_FOCUS_MINUTES = "totalFocusMinutes";
    private static final String FIELD_AVERAGE_FOCUS_SCORE = "averageFocusScore";
    private static final String FIELD_OVERALL_SCORE = "overallScore";
    private static final String FIELD_TOTAL_SESSIONS = "totalSessions";

    private static final String PREFS_FOCUS = "eco_bright_focus_prefs";
    private static final String PREF_ACTIVE_TASK_ID = "active_task_id";
    private static final String PREF_ACTIVE_TASK_TITLE = "active_task_title";
    private static final String PREF_ACTIVE_TASK_TOTAL_MINUTES = "active_task_total_minutes";
    private static final String PREF_ACTIVE_TASK_REMAINING_MILLIS = "active_task_remaining_millis";
    private static final String PREF_ACTIVE_TASK_IS_RUNNING = "active_task_is_running";
    private static final String PREF_ACTIVE_TASK_STARTED_AT = "active_task_started_at";
    private static final String PREF_ACTIVE_TASK_LAST_PAUSED_AT = "active_task_last_paused_at";
    private static final String PREF_SELECTED_SOUND_KEY = "selected_sound_key";
    private static final String PREF_SELECTED_SOUND_NAME = "selected_sound_name";
    private static final String PREF_TOTAL_FOCUS_MINUTES = "total_focus_minutes";
    private static final String PREF_TODAY_FOCUS_MINUTES = "today_focus_minutes";
    private static final String PREF_TODAY_FOCUS_DATE = "today_focus_date";
    private static final String EXTRA_QUICK_START = "quick_start";
    private static final String EXTRA_DURATION = "duration";
    private static final String EXTRA_SCORE = "score";
    private static final String EXTRA_NOISE = "noise";
    private static final String EXTRA_LUX = "lux";

    private static final long LOG_INTERVAL_MS = 60000L;
    private static final int MIN_TIMER_MINUTES = 5;

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final List<SoundOption> soundOptions = new ArrayList<>();
    private final int[] soundChipIds = new int[]{
            R.id.chip_focus_sound_rain,
            R.id.chip_focus_sound_forest,
            R.id.chip_focus_sound_cafe,
            R.id.chip_focus_sound_waves,
            R.id.chip_focus_sound_coffee,
            R.id.chip_focus_sound_fireplace
    };

    private final Runnable noiseRunnable = new Runnable() {
        @Override
        public void run() {
            updateNoiseReading();
            if (isTimerRunning) {
                mainHandler.postDelayed(this, 1000L);
            }
        }
    };
    private final Runnable environmentLogRunnable = new Runnable() {
        @Override
        public void run() {
            saveEnvironmentLog();
            if (isTimerRunning) {
                mainHandler.postDelayed(this, LOG_INTERVAL_MS);
            }
        }
    };
    private final Runnable lightFallbackRunnable = new Runnable() {
        @Override
        public void run() {
            if (isTimerRunning && lightSensor != null && !hasLightReading && !isCameraFallbackRunning) {
                requestCameraPermissionIfNeeded(true);
            }
        }
    };

    private TextView textViewTaskName;
    private TextView textViewTaskStatus;
    private TextView textViewTaskGoal;
    private TextView textViewTaskFocused;
    private TextView textViewTaskRemaining;
    private TextView textViewTimerValue;
    private TextView textViewTimerDurationValue;
    private TextView textViewSessionState;
    private TextView textViewZenModeStatus;
    private TextView textViewSelectedSound;
    private TextView textViewSoundCandidate;
    private TextView textViewLightValue;
    private TextView textViewLightStatus;
    private TextView textViewLightWarning;
    private TextView textViewNoiseValue;
    private TextView textViewNoiseStatus;
    private TextView textViewNoiseWarning;
    private TextView textViewStudyZoneStatus;
    private TextView textViewStudyZoneDetail;
    private TextView textViewWarningText;
    private View cardWarnings;
    private View cardStudyZone;
    private View cardLumineye;
    private View cardAura;

    private CountDownTimer countDownTimer;
    private MediaPlayer ambientPlayer;
    private MediaPlayer previewPlayer;
    private MediaPlayer timerStartPlayer;
    private MediaPlayer timerCompletePlayer;
    private MediaRecorder mediaRecorder;

    private FirebaseAuth firebaseAuth;
    private DatabaseReference databaseReference;
    private SharedPreferences sharedPreferences;
    private SensorManager sensorManager;
    private Sensor lightSensor;
    private LocationManager locationManager;
    private CameraManager cameraManager;
    private NotificationManager notificationManager;

    private String currentUserId;
    private String currentTaskId;
    private String currentTaskTitle;
    private String selectedSoundKey;
    private String selectedSoundName;
    private String candidateSoundKey;
    private String candidateSoundName;

    private long totalFocusTimeInMilliseconds = 25L * 60L * 1000L;
    private long remainingFocusTimeInMilliseconds = totalFocusTimeInMilliseconds;
    private boolean isTimerRunning;
    private boolean shouldResumeRunningSessionOnResume;
    private boolean resumeAmbientAfterPreview;
    private boolean isNoiseMonitoring;
    private boolean isLightMonitoring;
    private boolean isCameraFallbackRunning;
    private boolean hasLightReading;
    private boolean zenModeActive;
    private boolean dndFilterApplied;
    private boolean cameraStartRequested;
    private boolean isQuickSession;
    private boolean shouldStartQuickSession;

    private int currentTaskTotalMinutes = 25;
    private int baseFocusedMinutes;
    private int lightReadingCount;
    private int noiseReadingCount;
    private int lightLowThreshold = StudyZoneHelper.DEFAULT_LIGHT_LOW_THRESHOLD;
    private int lightHighThreshold = StudyZoneHelper.DEFAULT_LIGHT_HIGH_THRESHOLD;
    private int noiseThreshold = StudyZoneHelper.DEFAULT_NOISE_THRESHOLD;
    private int studyZoneRadius = StudyZoneHelper.DEFAULT_STUDY_ZONE_RADIUS_METERS;
    private int latestBrightnessValue = -1;
    private float latestLightValue = -1f;
    private float latestNoiseValue = -1f;
    private float totalLightValue;
    private float totalNoiseValue;
    private Location lastKnownLocation;

    private HandlerThread cameraThread;
    private Handler cameraHandler;
    private ImageReader imageReader;
    private CameraDevice cameraDevice;
    private CameraCaptureSession cameraCaptureSession;
    private String activeCameraId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_focus_session);

        firebaseAuth = FirebaseAuth.getInstance();
        databaseReference = FirebaseDatabase.getInstance().getReference();
        sharedPreferences = getSharedPreferences(PREFS_FOCUS, MODE_PRIVATE);
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
        cameraManager = (CameraManager) getSystemService(CAMERA_SERVICE);
        notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        StudyZoneHelper.ensureDemoModeDefault(sharedPreferences);
        FirebaseUser currentUser = firebaseAuth.getCurrentUser();
        if (currentUser != null) {
            currentUserId = currentUser.getUid();
        }
        if (sensorManager != null) {
            lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT);
        }

        bindViews();
        initializeStaticPlayers();
        buildAvailableSounds();
        setupSoundSelector();
        setupTimerControls();
        setupCardActions();
        loadEnvironmentThresholds();
        loadSelectedSoundFromStorage();
        loadSessionFromIntentOrStorage();
        syncSelectedSoundFromFirebase();
        syncThresholdsFromFirebase();
        updateAllUi();
        if (shouldStartQuickSession) {
            shouldStartQuickSession = false;
            mainHandler.post(this::startFocusTimer);
        }
    }

    private void bindViews() {
        textViewTaskName = findViewById(R.id.tv_focus_task_name);
        textViewTaskStatus = findViewById(R.id.tv_focus_task_status);
        textViewTaskGoal = findViewById(R.id.tv_focus_task_goal);
        textViewTaskFocused = findViewById(R.id.tv_focus_task_focused);
        textViewTaskRemaining = findViewById(R.id.tv_focus_task_remaining);
        textViewTimerValue = findViewById(R.id.tv_focus_timer);
        textViewTimerDurationValue = findViewById(R.id.tv_timer_duration_value);
        textViewSessionState = findViewById(R.id.tv_focus_session_state);
        textViewZenModeStatus = findViewById(R.id.tv_focus_zen_mode_status);
        textViewSelectedSound = findViewById(R.id.tv_focus_selected_sound);
        textViewSoundCandidate = findViewById(R.id.tv_focus_sound_candidate);
        textViewLightValue = findViewById(R.id.tv_focus_light_value);
        textViewLightStatus = findViewById(R.id.tv_focus_light_status);
        textViewLightWarning = findViewById(R.id.tv_focus_light_warning);
        textViewNoiseValue = findViewById(R.id.tv_focus_noise_value);
        textViewNoiseStatus = findViewById(R.id.tv_focus_noise_status);
        textViewNoiseWarning = findViewById(R.id.tv_focus_noise_warning);
        textViewStudyZoneStatus = findViewById(R.id.tv_focus_study_zone_status);
        textViewStudyZoneDetail = findViewById(R.id.tv_focus_study_zone_detail);
        textViewWarningText = findViewById(R.id.tv_focus_warning_text);
        cardWarnings = findViewById(R.id.card_focus_warnings);
        cardStudyZone = findViewById(R.id.card_focus_study_zone);
        cardLumineye = findViewById(R.id.card_focus_lumineye);
        cardAura = findViewById(R.id.card_focus_aura);
    }

    private void initializeStaticPlayers() {
        timerStartPlayer = MediaPlayer.create(this, R.raw.sound_timer_start);
        timerCompletePlayer = MediaPlayer.create(this, R.raw.sound_timer_complete);
    }

    private void buildAvailableSounds() {
        addSoundOption("rain", getString(R.string.sound_rain), R.drawable.rainy);
        addSoundOption("forest", getString(R.string.sound_forest), R.drawable.forest);
        addSoundOption("cafe", getString(R.string.sound_cafe), R.drawable.local_cafe);
        addSoundOption("waves", getString(R.string.sound_ocean), R.drawable.water_drop);
        addSoundOption("coffee", getString(R.string.sound_white_noise), R.drawable.coffee);
        addSoundOption("fireplace", getString(R.string.sound_bonfire), R.drawable.fireplace);
    }

    private void addSoundOption(String key, String name, int iconResId) {
        int rawResId = getSoundResourceId(key);
        if (rawResId != 0) {
            soundOptions.add(new SoundOption(key, name, iconResId, rawResId));
        }
    }

    private void setupSoundSelector() {
        bindChip(R.id.chip_focus_sound_rain, "rain");
        bindChip(R.id.chip_focus_sound_forest, "forest");
        bindChip(R.id.chip_focus_sound_cafe, "cafe");
        bindChip(R.id.chip_focus_sound_waves, "waves");
        bindChip(R.id.chip_focus_sound_coffee, "coffee");
        bindChip(R.id.chip_focus_sound_fireplace, "fireplace");

        Button buttonSelect = findViewById(R.id.btn_focus_sound_select);
        Button buttonStop = findViewById(R.id.btn_focus_sound_stop);

        if (buttonSelect != null) {
            buttonSelect.setOnClickListener(view -> selectCandidateSound());
        }
        if (buttonStop != null) {
            buttonStop.setOnClickListener(view -> {
                stopAmbientSound();
                Toast.makeText(this, getString(R.string.focus_sound_stopped), Toast.LENGTH_SHORT).show();
            });
        }
    }

    private void bindChip(int viewId, String soundKey) {
        View chip = findViewById(viewId);
        if (chip == null) {
            return;
        }
        chip.setOnClickListener(view -> {
            SoundOption option = findSoundOption(soundKey);
            if (option == null) {
                Toast.makeText(this, getString(R.string.sound_missing_message), Toast.LENGTH_SHORT).show();
                return;
            }
            candidateSoundKey = option.key;
            candidateSoundName = option.name;
            updateSelectedSoundUi();
        });
    }

    private void setupTimerControls() {
        bindClick(R.id.btn_timer_play, view -> startFocusTimer());
        bindClick(R.id.btn_timer_pause, view -> pauseFocusTimer());
        bindClick(R.id.btn_timer_stop, view -> stopFocusTimer(false));
    }

    private void setupCardActions() {
        if (cardStudyZone != null) {
            cardStudyZone.setOnClickListener(view -> {
                if (StudyZoneHelper.isDemoAlwaysInStudyZone(sharedPreferences)) {
                    openMapActivity();
                    return;
                }
                if (hasLocationPermission()) {
                    openMapActivity();
                } else {
                    requestLocationPermission();
                }
            });
        }

        if (cardLumineye != null) {
            cardLumineye.setOnClickListener(view -> handleLumineyeAction());
        }

        if (cardAura != null) {
            cardAura.setOnClickListener(view -> handleAuraAction());
        }
    }

    private void handleLumineyeAction() {
        if (lightSensor != null) {
            startLightMonitoring();
            updateLightUi();
            return;
        }
        requestCameraPermissionIfNeeded(true);
    }

    private void handleAuraAction() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.RECORD_AUDIO},
                    REQUEST_RECORD_AUDIO_PERMISSION
            );
            return;
        }
        startNoiseMonitoringIfAllowed();
    }

    private void bindClick(int viewId, View.OnClickListener listener) {
        View view = findViewById(viewId);
        if (view != null) {
            view.setOnClickListener(listener);
        }
    }

    private void loadEnvironmentThresholds() {
        lightLowThreshold = sharedPreferences.getInt(
                StudyZoneHelper.PREF_LIGHT_LOW_THRESHOLD,
                StudyZoneHelper.DEFAULT_LIGHT_LOW_THRESHOLD
        );
        lightHighThreshold = sharedPreferences.getInt(
                StudyZoneHelper.PREF_LIGHT_HIGH_THRESHOLD,
                StudyZoneHelper.DEFAULT_LIGHT_HIGH_THRESHOLD
        );
        noiseThreshold = sharedPreferences.getInt(
                StudyZoneHelper.PREF_NOISE_THRESHOLD,
                StudyZoneHelper.DEFAULT_NOISE_THRESHOLD
        );
        studyZoneRadius = StudyZoneHelper.getStudyZoneRadius(sharedPreferences);
        zenModeActive = sharedPreferences.getBoolean(StudyZoneHelper.PREF_ZEN_MODE_ACTIVE, false);
    }

    private void syncThresholdsFromFirebase() {
        if (currentUserId == null) {
            return;
        }

        databaseReference.child(NODE_USERS)
                .child(currentUserId)
                .child(NODE_SETTINGS)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        Integer remoteLow = snapshot.child(FIELD_LIGHT_LOW_THRESHOLD).getValue(Integer.class);
                        Integer remoteHigh = snapshot.child(FIELD_LIGHT_HIGH_THRESHOLD).getValue(Integer.class);
                        Integer remoteNoise = snapshot.child(FIELD_NOISE_THRESHOLD).getValue(Integer.class);
                        Integer remoteRadius = snapshot.child(FIELD_STUDY_ZONE_RADIUS).getValue(Integer.class);
                        Boolean remoteZenMode = snapshot.child(FIELD_ZEN_MODE).getValue(Boolean.class);
                        Boolean remoteZenEnabled = snapshot.child(FIELD_ZEN_MODE_ENABLED).getValue(Boolean.class);
                        Boolean remoteDemo = snapshot.child(FIELD_DEMO_ALWAYS_IN_STUDY_ZONE).getValue(Boolean.class);

                        if (remoteLow != null) {
                            lightLowThreshold = remoteLow;
                        }
                        if (remoteHigh != null) {
                            lightHighThreshold = remoteHigh;
                        }
                        if (remoteNoise != null) {
                            noiseThreshold = remoteNoise;
                        }
                        if (remoteRadius != null) {
                            studyZoneRadius = Math.max(
                                    StudyZoneHelper.MIN_STUDY_ZONE_RADIUS_METERS,
                                    Math.min(StudyZoneHelper.MAX_STUDY_ZONE_RADIUS_METERS, remoteRadius)
                            );
                        }
                        zenModeActive = Boolean.TRUE.equals(remoteZenMode);

                        sharedPreferences.edit()
                                .putInt(StudyZoneHelper.PREF_LIGHT_LOW_THRESHOLD, lightLowThreshold)
                                .putInt(StudyZoneHelper.PREF_LIGHT_HIGH_THRESHOLD, lightHighThreshold)
                                .putInt(StudyZoneHelper.PREF_NOISE_THRESHOLD, noiseThreshold)
                                .putInt(StudyZoneHelper.PREF_STUDY_ZONE_RADIUS, studyZoneRadius)
                                .putBoolean(StudyZoneHelper.PREF_ZEN_MODE_ACTIVE, zenModeActive)
                                .putBoolean(StudyZoneHelper.PREF_ZEN_MODE_ENABLED, Boolean.TRUE.equals(remoteZenEnabled))
                                .putBoolean(StudyZoneHelper.PREF_DEMO_ALWAYS_IN_STUDY_ZONE, remoteDemo == null || remoteDemo)
                                .apply();

                        updateAllUi();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        updateAllUi();
                    }
                });
    }

    private void loadSelectedSoundFromStorage() {
        selectedSoundKey = sharedPreferences.getString(PREF_SELECTED_SOUND_KEY, null);
        selectedSoundName = sharedPreferences.getString(PREF_SELECTED_SOUND_NAME, null);

        SoundOption selectedOption = findSoundOption(selectedSoundKey);
        if (selectedOption == null && !soundOptions.isEmpty()) {
            selectedOption = soundOptions.get(0);
            saveSelectedSound(selectedOption.key, selectedOption.name, false);
        } else if (selectedOption != null && TextUtils.isEmpty(selectedSoundName)) {
            selectedSoundName = selectedOption.name;
            sharedPreferences.edit().putString(PREF_SELECTED_SOUND_NAME, selectedSoundName).apply();
        }

        candidateSoundKey = selectedOption != null ? selectedOption.key : null;
        candidateSoundName = selectedOption != null ? selectedOption.name : null;
    }

    private void syncSelectedSoundFromFirebase() {
        if (currentUserId == null) {
            return;
        }

        databaseReference.child(NODE_USERS)
                .child(currentUserId)
                .child(NODE_SETTINGS)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        String firebaseKey = snapshot.child(FIELD_SELECTED_SOUND_KEY).getValue(String.class);
                        String firebaseName = snapshot.child(FIELD_SELECTED_SOUND_NAME).getValue(String.class);
                        SoundOption option = findSoundOption(firebaseKey);
                        if (option == null) {
                            return;
                        }
                        selectedSoundKey = option.key;
                        selectedSoundName = TextUtils.isEmpty(firebaseName) ? option.name : firebaseName;
                        candidateSoundKey = option.key;
                        candidateSoundName = option.name;
                        saveSelectedSound(selectedSoundKey, selectedSoundName, false);
                        updateSelectedSoundUi();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        updateSelectedSoundUi();
                    }
                });
    }

    private void loadSessionFromIntentOrStorage() {
        Intent intent = getIntent();
        if (intent != null && intent.getBooleanExtra(EXTRA_QUICK_START, false)) {
            loadQuickSessionFromIntent(intent);
            shouldStartQuickSession = true;
            return;
        }

        boolean hasIntentTask = intent != null
                && (!TextUtils.isEmpty(intent.getStringExtra("taskId"))
                || !TextUtils.isEmpty(intent.getStringExtra("taskTitle"))
                || intent.hasExtra("durationMinutes"));
        if (hasIntentTask) {
            loadSessionFromIntent(intent);
            saveActiveFocusSession(false, false);
            return;
        }

        if (restoreSessionFromPreferences()) {
            return;
        }

        restoreSessionFromFirebase();
    }

    private void loadSessionFromIntent(Intent intent) {
        currentTaskId = intent.getStringExtra("taskId");
        currentTaskTitle = intent.getStringExtra("taskTitle");
        baseFocusedMinutes = intent.getIntExtra("focusedMinutes", 0);
        currentTaskTotalMinutes = intent.getIntExtra("durationMinutes", 25);
        int remainingMinutes = intent.getIntExtra(
                "remainingMinutes",
                Math.max(currentTaskTotalMinutes - baseFocusedMinutes, MIN_TIMER_MINUTES)
        );
        remainingMinutes = Math.max(remainingMinutes, MIN_TIMER_MINUTES);
        totalFocusTimeInMilliseconds = remainingMinutes * 60L * 1000L;
        remainingFocusTimeInMilliseconds = totalFocusTimeInMilliseconds;

        if (TextUtils.isEmpty(currentTaskTitle)) {
            currentTaskTitle = getString(R.string.focus_task_default_title);
        }
    }

    private void loadQuickSessionFromIntent(Intent intent) {
        currentTaskId = null;
        currentTaskTitle = getString(R.string.quick_focus_title);
        baseFocusedMinutes = 0;
        isQuickSession = true;
        currentTaskTotalMinutes = Math.max(intent.getIntExtra(EXTRA_DURATION, 25), 1);
        totalFocusTimeInMilliseconds = currentTaskTotalMinutes * 60L * 1000L;
        remainingFocusTimeInMilliseconds = totalFocusTimeInMilliseconds;
        clearActiveFocusSession();
    }

    private boolean restoreSessionFromPreferences() {
        String savedTaskTitle = sharedPreferences.getString(PREF_ACTIVE_TASK_TITLE, null);
        long savedRemaining = sharedPreferences.getLong(PREF_ACTIVE_TASK_REMAINING_MILLIS, -1L);
        if (TextUtils.isEmpty(savedTaskTitle) || savedRemaining < 0L) {
            applyDefaultSession();
            return false;
        }

        currentTaskId = sharedPreferences.getString(PREF_ACTIVE_TASK_ID, null);
        currentTaskTitle = savedTaskTitle;
        currentTaskTotalMinutes = sharedPreferences.getInt(PREF_ACTIVE_TASK_TOTAL_MINUTES, 25);
        totalFocusTimeInMilliseconds = currentTaskTotalMinutes * 60L * 1000L;
        remainingFocusTimeInMilliseconds = savedRemaining;

        boolean wasRunning = sharedPreferences.getBoolean(PREF_ACTIVE_TASK_IS_RUNNING, false);
        if (wasRunning) {
            long startedAt = sharedPreferences.getLong(PREF_ACTIVE_TASK_STARTED_AT, System.currentTimeMillis());
            long elapsed = Math.max(System.currentTimeMillis() - startedAt, 0L);
            remainingFocusTimeInMilliseconds = Math.max(savedRemaining - elapsed, 0L);
            if (remainingFocusTimeInMilliseconds <= 0L) {
                handleTimerCompletion();
                return true;
            }
            shouldResumeRunningSessionOnResume = true;
        }
        return true;
    }

    private void restoreSessionFromFirebase() {
        if (currentUserId == null) {
            applyDefaultSession();
            return;
        }

        databaseReference.child(NODE_USERS)
                .child(currentUserId)
                .child(NODE_ACTIVE_FOCUS_SESSION)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        String taskTitle = snapshot.child(FIELD_TASK_TITLE).getValue(String.class);
                        Long remainingMillis = snapshot.child(FIELD_REMAINING_MILLIS).getValue(Long.class);
                        if (TextUtils.isEmpty(taskTitle) || remainingMillis == null) {
                            applyDefaultSession();
                            updateAllUi();
                            return;
                        }

                        currentTaskId = snapshot.child(FIELD_TASK_ID).getValue(String.class);
                        currentTaskTitle = taskTitle;
                        Integer totalMinutes = snapshot.child(FIELD_TOTAL_MINUTES).getValue(Integer.class);
                        currentTaskTotalMinutes = totalMinutes != null ? totalMinutes : 25;
                        totalFocusTimeInMilliseconds = currentTaskTotalMinutes * 60L * 1000L;
                        remainingFocusTimeInMilliseconds = remainingMillis;

                        String activeSoundKey = snapshot.child(FIELD_SELECTED_SOUND_KEY).getValue(String.class);
                        SoundOption option = findSoundOption(activeSoundKey);
                        if (option != null) {
                            selectedSoundKey = option.key;
                            selectedSoundName = option.name;
                            candidateSoundKey = option.key;
                            candidateSoundName = option.name;
                            saveSelectedSound(option.key, option.name, false);
                        }

                        boolean wasRunning = Boolean.TRUE.equals(snapshot.child(FIELD_IS_RUNNING).getValue(Boolean.class));
                        if (wasRunning) {
                            long startedAt = getSnapshotLong(snapshot, FIELD_STARTED_AT);
                            long elapsed = Math.max(System.currentTimeMillis() - startedAt, 0L);
                            remainingFocusTimeInMilliseconds = Math.max(remainingMillis - elapsed, 0L);
                            if (remainingFocusTimeInMilliseconds <= 0L) {
                                handleTimerCompletion();
                                return;
                            }
                            shouldResumeRunningSessionOnResume = true;
                        }

                        saveActiveFocusSession(wasRunning, !wasRunning);
                        updateAllUi();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        applyDefaultSession();
                        updateAllUi();
                    }
                });
    }

    private long getSnapshotLong(DataSnapshot snapshot, String fieldName) {
        Long value = snapshot.child(fieldName).getValue(Long.class);
        return value != null ? value : 0L;
    }

    private void applyDefaultSession() {
        currentTaskId = null;
        currentTaskTitle = getString(R.string.focus_task_default_title);
        currentTaskTotalMinutes = 25;
        baseFocusedMinutes = 0;
        totalFocusTimeInMilliseconds = currentTaskTotalMinutes * 60L * 1000L;
        remainingFocusTimeInMilliseconds = totalFocusTimeInMilliseconds;
    }

    private void selectCandidateSound() {
        SoundOption option = findSoundOption(candidateSoundKey);
        if (option == null) {
            Toast.makeText(this, getString(R.string.sound_missing_message), Toast.LENGTH_SHORT).show();
            return;
        }

        stopPreviewSound();
        saveSelectedSound(option.key, option.name, true);
        recreateAmbientPlayerIfNeeded();
        updateSelectedSoundUi();
    }

    private void previewCandidateSound() {
        SoundOption option = findSoundOption(candidateSoundKey);
        if (option == null) {
            Toast.makeText(this, getString(R.string.sound_missing_message), Toast.LENGTH_SHORT).show();
            return;
        }

        resumeAmbientAfterPreview = isTimerRunning && ambientPlayer != null && ambientPlayer.isPlaying();
        pauseAmbientSound();
        releasePreviewPlayer();
        previewPlayer = MediaPlayer.create(this, option.rawResId);
        if (previewPlayer == null) {
            Toast.makeText(this, getString(R.string.sound_missing_message), Toast.LENGTH_SHORT).show();
            return;
        }
        previewPlayer.setOnCompletionListener(player -> {
            releasePreviewPlayer();
            if (resumeAmbientAfterPreview && isTimerRunning) {
                startAmbientSound();
            }
        });
        previewPlayer.start();
        Toast.makeText(this, getString(R.string.focus_preview_playing), Toast.LENGTH_SHORT).show();
    }

    private void stopPreviewSound() {
        boolean hadPreview = previewPlayer != null;
        resumeAmbientAfterPreview = false;
        if (previewPlayer != null) {
            if (previewPlayer.isPlaying()) {
                previewPlayer.stop();
            }
            releasePreviewPlayer();
        }
        if (hadPreview) {
            Toast.makeText(this, getString(R.string.focus_preview_stopped), Toast.LENGTH_SHORT).show();
        }
        if (isTimerRunning) {
            startAmbientSound();
        }
    }

    private void saveSelectedSound(String soundKey, String soundName, boolean showToast) {
        selectedSoundKey = soundKey;
        selectedSoundName = soundName;
        sharedPreferences.edit()
                .putString(PREF_SELECTED_SOUND_KEY, soundKey)
                .putString(PREF_SELECTED_SOUND_NAME, soundName)
                .apply();

        if (currentUserId != null) {
            databaseReference.child(NODE_USERS)
                    .child(currentUserId)
                    .child(NODE_SETTINGS)
                    .child(FIELD_SELECTED_SOUND_KEY)
                    .setValue(soundKey);
            databaseReference.child(NODE_USERS)
                    .child(currentUserId)
                    .child(NODE_SETTINGS)
                    .child(FIELD_SELECTED_SOUND_NAME)
                    .setValue(soundName);
            databaseReference.child(NODE_USERS)
                    .child(currentUserId)
                    .child(NODE_ACTIVE_FOCUS_SESSION)
                    .child(FIELD_SELECTED_SOUND_KEY)
                    .setValue(soundKey);
        }

        if (showToast) {
            Toast.makeText(this, getString(R.string.focus_sound_saved), Toast.LENGTH_SHORT).show();
        }
    }

    private void startFocusTimer() {
        if (remainingFocusTimeInMilliseconds <= 0L || isTimerRunning) {
            return;
        }

        loadEnvironmentThresholds();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.POST_NOTIFICATIONS},
                    REQUEST_NOTIFICATIONS_PERMISSION
            );
        }

        SoundOption selectedOption = findSoundOption(selectedSoundKey);
        if (selectedOption == null && !soundOptions.isEmpty()) {
            selectedOption = soundOptions.get(0);
            saveSelectedSound(selectedOption.key, selectedOption.name, false);
        }
        if (selectedOption == null) {
            Toast.makeText(this, getString(R.string.focus_sound_silent), Toast.LENGTH_SHORT).show();
        }

        resetSessionReadings();
        applyZenModeForFocusIfEnabled();
        playTimerStartSound();
        startCountdown();
        stopPreviewSound();
        startAmbientSound();
        startMonitoring();
        updateAllUi();
    }

    private void startCountdown() {
        cancelCountDown();
        countDownTimer = new CountDownTimer(remainingFocusTimeInMilliseconds, 1000L) {
            @Override
            public void onTick(long millisUntilFinished) {
                remainingFocusTimeInMilliseconds = millisUntilFinished;
                updateAllUi();
            }

            @Override
            public void onFinish() {
                remainingFocusTimeInMilliseconds = 0L;
                handleTimerCompletion();
            }
        };
        countDownTimer.start();
        isTimerRunning = true;
        saveActiveFocusSession(true, false);
    }

    private void pauseFocusTimer() {
        if (!isTimerRunning) {
            return;
        }
        cancelCountDown();
        isTimerRunning = false;
        pauseAmbientSound();
        stopMonitoring();
        restoreDndIfNeeded();
        saveActiveFocusSession(false, true);
        updateAllUi();
    }

    private void stopFocusTimer(boolean completed) {
        cancelCountDown();
        isTimerRunning = false;
        pauseAmbientSound();
        stopAmbientSound();
        stopPreviewSound();
        stopMonitoring();
        restoreDndIfNeeded();

        if (completed) {
            handleTimerCompletion();
            return;
        }

        int focusedMinutes = calculateRecordableFocusedMinutes();
        if (focusedMinutes > 0) {
            saveCompletedFocusSession(focusedMinutes, false);
            if (!isQuickSession) {
                updateTaskProgress(focusedMinutes);
            }
            Toast.makeText(this, getString(R.string.session_saved_message), Toast.LENGTH_SHORT).show();
        }
        remainingFocusTimeInMilliseconds = totalFocusTimeInMilliseconds;
        clearActiveFocusSession();
        updateAllUi();
    }

    private void handleTimerCompletion() {
        cancelCountDown();
        isTimerRunning = false;
        stopAmbientSound();
        stopPreviewSound();
        stopMonitoring();
        restoreDndIfNeeded();
        playTimerCompleteSound();
        int focusedMinutes = calculateRecordableFocusedMinutes();
        SessionResult sessionResult = saveCompletedFocusSession(focusedMinutes, true);
        if (!isQuickSession) {
            updateTaskProgress(focusedMinutes);
        }
        clearActiveFocusSession();
        Toast.makeText(this, getString(R.string.focus_session_completed_message), Toast.LENGTH_SHORT).show();
        updateAllUi();
        Intent summaryIntent = new Intent(this, SessionSummaryActivity.class);
        summaryIntent.putExtra(EXTRA_SCORE, sessionResult.focusScore);
        summaryIntent.putExtra(EXTRA_DURATION, sessionResult.durationMinutes);
        summaryIntent.putExtra(EXTRA_NOISE, sessionResult.averageNoise);
        summaryIntent.putExtra(EXTRA_LUX, sessionResult.averageLux);
        startActivity(summaryIntent);
    }

    private void startMonitoring() {
        hasLightReading = false;
        startLightMonitoring();
        startNoiseMonitoringIfAllowed();
        scheduleEnvironmentLogging();
        checkStudyZoneStatus();
    }

    private void stopMonitoring() {
        stopLightMonitoring();
        stopNoiseMonitoring();
        mainHandler.removeCallbacks(noiseRunnable);
        mainHandler.removeCallbacks(environmentLogRunnable);
        mainHandler.removeCallbacks(lightFallbackRunnable);
    }

    private void startLightMonitoring() {
        if (lightSensor != null && sensorManager != null) {
            if (!isLightMonitoring) {
                sensorManager.registerListener(this, lightSensor, SensorManager.SENSOR_DELAY_NORMAL);
                isLightMonitoring = true;
            }
            mainHandler.removeCallbacks(lightFallbackRunnable);
            mainHandler.postDelayed(lightFallbackRunnable, 3000L);
            return;
        }

        requestCameraPermissionIfNeeded(false);
    }

    private void stopLightMonitoring() {
        if (sensorManager != null && isLightMonitoring) {
            sensorManager.unregisterListener(this, lightSensor);
            isLightMonitoring = false;
        }
        stopCameraFallback();
    }

    private void requestCameraPermissionIfNeeded(boolean explicitUserAction) {
        cameraStartRequested = explicitUserAction || isTimerRunning;
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            startCameraFallback();
            return;
        }

        textViewLightStatus.setText(getString(R.string.focus_camera_permission_required));
        if (explicitUserAction || isTimerRunning) {
            Toast.makeText(this, getString(R.string.focus_camera_permission_required), Toast.LENGTH_SHORT).show();
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.CAMERA},
                    REQUEST_CAMERA_PERMISSION
            );
        }
        updateWarnings();
    }

    private void startCameraFallback() {
        if (isCameraFallbackRunning || cameraManager == null) {
            return;
        }

        try {
            activeCameraId = chooseCameraId();
            if (activeCameraId == null) {
                textViewLightStatus.setText(getString(R.string.focus_camera_fallback_unavailable));
                return;
            }

            startCameraThread();
            imageReader = ImageReader.newInstance(
                    chooseCameraSize(activeCameraId).getWidth(),
                    chooseCameraSize(activeCameraId).getHeight(),
                    ImageFormat.YUV_420_888,
                    2
            );
            imageReader.setOnImageAvailableListener(reader -> {
                Image image = null;
                try {
                    image = reader.acquireLatestImage();
                    if (image == null) {
                        return;
                    }
                    int brightness = computeAverageBrightness(image);
                    image.close();
                    image = null;
                    final int brightnessFinal = brightness;
                    mainHandler.post(() -> updateCameraLightReading(brightnessFinal));
                } catch (Exception ignored) {
                    if (image != null) {
                        image.close();
                    }
                }
            }, cameraHandler);

            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                return;
            }

            cameraManager.openCamera(activeCameraId, new CameraDevice.StateCallback() {
                @Override
                public void onOpened(@NonNull CameraDevice camera) {
                    cameraDevice = camera;
                    try {
                        camera.createCaptureSession(
                                Arrays.asList(imageReader.getSurface()),
                                new CameraCaptureSession.StateCallback() {
                                    @Override
                                    public void onConfigured(@NonNull CameraCaptureSession session) {
                                        cameraCaptureSession = session;
                                        try {
                                            CaptureRequest.Builder builder = camera.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW);
                                            builder.addTarget(imageReader.getSurface());
                                            builder.set(CaptureRequest.CONTROL_MODE, CaptureRequest.CONTROL_MODE_AUTO);
                                            session.setRepeatingRequest(builder.build(), null, cameraHandler);
                                            isCameraFallbackRunning = true;
                                            textViewLightStatus.setText(getString(R.string.focus_light_mode_camera));
                                            updateWarnings();
                                        } catch (Exception exception) {
                                            stopCameraFallback();
                                        }
                                    }

                                    @Override
                                    public void onConfigureFailed(@NonNull CameraCaptureSession session) {
                                        stopCameraFallback();
                                    }
                                },
                                cameraHandler
                        );
                    } catch (Exception exception) {
                        stopCameraFallback();
                    }
                }

                @Override
                public void onDisconnected(@NonNull CameraDevice camera) {
                    stopCameraFallback();
                }

                @Override
                public void onError(@NonNull CameraDevice camera, int error) {
                    stopCameraFallback();
                }
            }, cameraHandler);
        } catch (Exception exception) {
            stopCameraFallback();
            textViewLightStatus.setText(getString(R.string.focus_camera_fallback_unavailable));
        }
    }

    private void startCameraThread() {
        if (cameraThread != null) {
            return;
        }
        cameraThread = new HandlerThread("EcoBrightCameraThread");
        cameraThread.start();
        cameraHandler = new Handler(cameraThread.getLooper());
    }

    private void stopCameraFallback() {
        isCameraFallbackRunning = false;
        if (cameraCaptureSession != null) {
            try {
                cameraCaptureSession.stopRepeating();
            } catch (Exception ignored) {
            }
            cameraCaptureSession.close();
            cameraCaptureSession = null;
        }
        if (cameraDevice != null) {
            cameraDevice.close();
            cameraDevice = null;
        }
        if (imageReader != null) {
            imageReader.close();
            imageReader = null;
        }
        if (cameraThread != null) {
            cameraThread.quitSafely();
            cameraThread = null;
            cameraHandler = null;
        }
    }

    private String chooseCameraId() throws Exception {
        String fallbackId = null;
        for (String cameraId : cameraManager.getCameraIdList()) {
            CameraCharacteristics characteristics = cameraManager.getCameraCharacteristics(cameraId);
            Integer facing = characteristics.get(CameraCharacteristics.LENS_FACING);
            if (facing != null && facing == CameraCharacteristics.LENS_FACING_FRONT) {
                return cameraId;
            }
            if (fallbackId == null) {
                fallbackId = cameraId;
            }
        }
        return fallbackId;
    }

    private Size chooseCameraSize(String cameraId) throws Exception {
        CameraCharacteristics characteristics = cameraManager.getCameraCharacteristics(cameraId);
        StreamConfigurationMap map = characteristics.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP);
        if (map == null) {
            return new Size(320, 240);
        }
        Size[] sizes = map.getOutputSizes(ImageFormat.YUV_420_888);
        if (sizes == null || sizes.length == 0) {
            return new Size(320, 240);
        }
        Size smallest = sizes[0];
        for (Size size : sizes) {
            if (size.getWidth() * size.getHeight() < smallest.getWidth() * smallest.getHeight()) {
                smallest = size;
            }
        }
        return smallest;
    }

    private int computeAverageBrightness(Image image) {
        Image.Plane plane = image.getPlanes()[0];
        ByteBuffer buffer = plane.getBuffer();
        int rowStride = plane.getRowStride();
        int pixelStride = plane.getPixelStride();
        int width = image.getWidth();
        int height = image.getHeight();

        byte[] data = new byte[buffer.remaining()];
        buffer.get(data);
        long sum = 0L;
        int count = 0;
        int stepY = Math.max(1, height / 24);
        int stepX = Math.max(1, width / 24);

        for (int y = 0; y < height; y += stepY) {
            int rowOffset = y * rowStride;
            for (int x = 0; x < width; x += stepX) {
                int offset = rowOffset + x * pixelStride;
                if (offset >= 0 && offset < data.length) {
                    sum += data[offset] & 0xFF;
                    count++;
                }
            }
        }

        return count == 0 ? 0 : (int) (sum / count);
    }

    private void updateCameraLightReading(int brightnessValue) {
        latestBrightnessValue = brightnessValue;
        latestLightValue = brightnessValue * 4f;
        hasLightReading = true;
        totalLightValue += latestLightValue;
        lightReadingCount++;
        updateLightUi();
    }

    private void startNoiseMonitoringIfAllowed() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            textViewNoiseStatus.setText(getString(R.string.noise_microphone_required));
            Toast.makeText(this, getString(R.string.noise_microphone_required), Toast.LENGTH_SHORT).show();
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.RECORD_AUDIO},
                    REQUEST_RECORD_AUDIO_PERMISSION
            );
            updateWarnings();
            return;
        }

        if (isNoiseMonitoring) {
            return;
        }

        try {
            mediaRecorder = new MediaRecorder();
            mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP);
            mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB);
            mediaRecorder.setOutputFile(getCacheDir().getAbsolutePath() + "/focus-noise.3gp");
            mediaRecorder.prepare();
            mediaRecorder.start();
            isNoiseMonitoring = true;
            mainHandler.removeCallbacks(noiseRunnable);
            mainHandler.post(noiseRunnable);
        } catch (Exception exception) {
            stopNoiseMonitoring();
            textViewNoiseStatus.setText(getString(R.string.microphone_unavailable_message));
            Toast.makeText(this, getString(R.string.microphone_unavailable_message), Toast.LENGTH_SHORT).show();
        }
    }

    private void stopNoiseMonitoring() {
        isNoiseMonitoring = false;
        if (mediaRecorder != null) {
            try {
                mediaRecorder.stop();
            } catch (RuntimeException ignored) {
            }
            try {
                mediaRecorder.reset();
                mediaRecorder.release();
            } catch (RuntimeException ignored) {
            }
            mediaRecorder = null;
        }
    }

    private void updateNoiseReading() {
        if (mediaRecorder == null) {
            return;
        }

        int amplitude;
        try {
            amplitude = mediaRecorder.getMaxAmplitude();
        } catch (RuntimeException exception) {
            stopNoiseMonitoring();
            textViewNoiseStatus.setText(getString(R.string.microphone_unavailable_message));
            updateWarnings();
            return;
        }
        double decibel = 20d * Math.log10(Math.max(1, amplitude));
        latestNoiseValue = (float) decibel;
        totalNoiseValue += latestNoiseValue;
        noiseReadingCount++;

        textViewNoiseValue.setText(getString(R.string.focus_noise_value, latestNoiseValue));
        if (latestNoiseValue < 50f) {
            textViewNoiseStatus.setText(getString(R.string.focus_noise_quiet));
            textViewNoiseWarning.setText(getString(R.string.focus_warning_none));
        } else if (latestNoiseValue <= noiseThreshold) {
            textViewNoiseStatus.setText(getString(R.string.focus_noise_moderate));
            textViewNoiseWarning.setText(getString(R.string.focus_warning_none));
        } else {
            textViewNoiseStatus.setText(getString(R.string.focus_noise_warning));
            textViewNoiseWarning.setText(getString(R.string.high_noise_sound_activated));
            if (isTimerRunning && (ambientPlayer == null || !ambientPlayer.isPlaying())) {
                startAmbientSound();
                Toast.makeText(this, getString(R.string.high_noise_sound_activated), Toast.LENGTH_SHORT).show();
            }
        }
        updateWarnings();
    }

    private void scheduleEnvironmentLogging() {
        mainHandler.removeCallbacks(environmentLogRunnable);
        mainHandler.postDelayed(environmentLogRunnable, LOG_INTERVAL_MS);
    }

    private void saveEnvironmentLog() {
        if (!isTimerRunning || currentUserId == null) {
            return;
        }

        String logId = databaseReference.child(NODE_USERS)
                .child(currentUserId)
                .child(NODE_ENVIRONMENT_LOGS)
                .push()
                .getKey();
        if (logId == null) {
            return;
        }

        HashMap<String, Object> values = new HashMap<>();
        values.put(FIELD_LUX, latestLightValue >= 0f ? latestLightValue : 0f);
        values.put(FIELD_NOISE_LEVEL, latestNoiseValue >= 0f ? latestNoiseValue : 0f);
        values.put(FIELD_LOCATION_NAME, StudyZoneHelper.STUDY_ZONE_NAME);
        values.put(FIELD_TIMESTAMP, System.currentTimeMillis());

        databaseReference.child(NODE_USERS)
                .child(currentUserId)
                .child(NODE_ENVIRONMENT_LOGS)
                .child(logId)
                .setValue(values);
    }

    private void startAmbientSound() {
        SoundOption option = findSoundOption(selectedSoundKey);
        if (option == null) {
            releaseAmbientPlayer();
            return;
        }

        if (ambientPlayer == null) {
            ambientPlayer = MediaPlayer.create(this, option.rawResId);
            if (ambientPlayer == null) {
                Toast.makeText(this, getString(R.string.sound_missing_message), Toast.LENGTH_SHORT).show();
                return;
            }
            ambientPlayer.setLooping(true);
        }

        try {
            if (!ambientPlayer.isPlaying()) {
                ambientPlayer.start();
            }
        } catch (IllegalStateException exception) {
            releaseAmbientPlayer();
        }
    }

    private void pauseAmbientSound() {
        try {
            if (ambientPlayer != null && ambientPlayer.isPlaying()) {
                ambientPlayer.pause();
            }
        } catch (IllegalStateException ignored) {
        }
    }

    private void stopAmbientSound() {
        if (ambientPlayer != null) {
            try {
                if (ambientPlayer.isPlaying()) {
                    ambientPlayer.stop();
                }
            } catch (IllegalStateException ignored) {
            }
            releaseAmbientPlayer();
        }
    }

    private void recreateAmbientPlayerIfNeeded() {
        releaseAmbientPlayer();
        if (isTimerRunning) {
            startAmbientSound();
        }
    }

    private void releaseAmbientPlayer() {
        if (ambientPlayer != null) {
            try {
                ambientPlayer.release();
            } catch (IllegalStateException ignored) {
            }
            ambientPlayer = null;
        }
    }

    private void releasePreviewPlayer() {
        if (previewPlayer != null) {
            try {
                previewPlayer.release();
            } catch (IllegalStateException ignored) {
            }
            previewPlayer = null;
        }
    }

    private void playTimerStartSound() {
        if (timerStartPlayer != null) {
            timerStartPlayer.seekTo(0);
            timerStartPlayer.start();
        }
    }

    private void playTimerCompleteSound() {
        if (timerCompletePlayer != null) {
            timerCompletePlayer.seekTo(0);
            timerCompletePlayer.start();
        }
    }

    private void applyZenModeForFocusIfEnabled() {
        if (!sharedPreferences.getBoolean(StudyZoneHelper.PREF_ZEN_MODE_ENABLED, false)) {
            updateZenModeStatusUi();
            return;
        }

        if (!hasDndPolicyAccess()) {
            Toast.makeText(this, getString(R.string.zen_mode_grant_access_message), Toast.LENGTH_LONG).show();
            openDndPolicyAccessSettings();
            updateZenModeStatusUi();
            return;
        }

        try {
            notificationManager.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_NONE);
            dndFilterApplied = true;
        } catch (SecurityException exception) {
            dndFilterApplied = false;
            Toast.makeText(this, getString(R.string.zen_mode_grant_access_message), Toast.LENGTH_LONG).show();
        }
        updateZenModeStatusUi();
    }

    private void restoreDndIfNeeded() {
        if (!dndFilterApplied || notificationManager == null) {
            return;
        }

        try {
            if (hasDndPolicyAccess()) {
                notificationManager.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_ALL);
            }
        } catch (SecurityException ignored) {
        }
        dndFilterApplied = false;
        updateZenModeStatusUi();
    }

    private boolean hasDndPolicyAccess() {
        return notificationManager != null && notificationManager.isNotificationPolicyAccessGranted();
    }

    private void openDndPolicyAccessSettings() {
        try {
            startActivity(new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS));
        } catch (Exception ignored) {
        }
    }

    private int calculateRecordableFocusedMinutes() {
        long elapsedMillis = Math.max(totalFocusTimeInMilliseconds - remainingFocusTimeInMilliseconds, 0L);
        if (remainingFocusTimeInMilliseconds <= 0L) {
            elapsedMillis = Math.max(totalFocusTimeInMilliseconds, elapsedMillis);
        }
        if (elapsedMillis < 60000L) {
            return 0;
        }
        int focusedMinutes = (int) (elapsedMillis / 60000L);
        return Math.max(focusedMinutes, 1);
    }

    private void resetSessionReadings() {
        totalLightValue = 0f;
        totalNoiseValue = 0f;
        lightReadingCount = 0;
        noiseReadingCount = 0;
    }

    private SessionResult buildSessionResult(int sessionMinutes, boolean sessionCompleted) {
        float averageLux = lightReadingCount > 0 ? totalLightValue / lightReadingCount : 0f;
        float averageNoise = noiseReadingCount > 0 ? totalNoiseValue / noiseReadingCount : 0f;
        int score = calculateFocusScore(averageLux, averageNoise, sessionCompleted);
        return new SessionResult(sessionMinutes, averageLux, averageNoise, score);
    }

    private int calculateFocusScore(float averageLux, float averageNoise, boolean sessionCompleted) {
        int penalty = 0;
        int bonus = 0;

        if (averageNoise > noiseThreshold) {
            penalty += 20;
        }
        if (averageLux > 0f && (averageLux < lightLowThreshold || averageLux > lightHighThreshold)) {
            penalty += 15;
        }
        if (sessionCompleted) {
            bonus += 10;
        }

        return Math.max(0, Math.min(100, 100 - penalty + bonus));
    }

    private SessionResult saveCompletedFocusSession(int sessionMinutes, boolean sessionCompleted) {
        SessionResult sessionResult = buildSessionResult(Math.max(sessionMinutes, 0), sessionCompleted);
        if (sessionMinutes <= 0) {
            return sessionResult;
        }

        updateLocalFocusCounters(sessionMinutes);

        if (currentUserId == null) {
            return sessionResult;
        }

        String sessionId = databaseReference.child(NODE_USERS)
                .child(currentUserId)
                .child(NODE_FOCUS_SESSIONS)
                .push()
                .getKey();
        if (sessionId == null) {
            return sessionResult;
        }

        long now = System.currentTimeMillis();

        HashMap<String, Object> values = new HashMap<>();
        values.put(FIELD_TASK_ID, currentTaskId);
        values.put(FIELD_TASK_TITLE, currentTaskTitle);
        values.put(FIELD_DURATION_MINUTES, sessionMinutes);
        values.put(FIELD_FOCUS_SCORE, sessionResult.focusScore);
        values.put(FIELD_COMPLETED_AT, now);
        values.put(FIELD_TIMESTAMP, now);
        values.put(FIELD_DATE, now);
        values.put(FIELD_AVG_LUX, sessionResult.averageLux);
        values.put(FIELD_AVG_NOISE, sessionResult.averageNoise);

        databaseReference.child(NODE_USERS)
                .child(currentUserId)
                .child(NODE_FOCUS_SESSIONS)
                .child(sessionId)
                .setValue(values)
                .addOnSuccessListener(unused ->
                        Toast.makeText(this, getString(R.string.session_saved_message), Toast.LENGTH_SHORT).show()
                );
        updateLeaderboardStats(sessionMinutes, sessionResult.focusScore);
        return sessionResult;
    }

    private void updateLeaderboardStats(int sessionMinutes, int newScore) {
        if (currentUserId == null || sessionMinutes <= 0) {
            return;
        }

        DatabaseReference statsReference = databaseReference.child(NODE_USERS)
                .child(currentUserId)
                .child(NODE_STATS);

        statsReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                int previousMinutes = readIntValue(snapshot.child(FIELD_TOTAL_FOCUS_MINUTES));
                int previousAverageScore = readIntValue(snapshot.child(FIELD_AVERAGE_FOCUS_SCORE));
                int previousSessions = readIntValue(snapshot.child(FIELD_TOTAL_SESSIONS));

                int totalSessions = previousSessions + 1;
                int totalFocusMinutes = previousMinutes + sessionMinutes;
                int averageFocusScore = totalSessions > 0
                        ? ((previousAverageScore * previousSessions) + newScore) / totalSessions
                        : newScore;
                int overallScore = Math.round((totalFocusMinutes * 0.6f) + (averageFocusScore * 0.4f));

                HashMap<String, Object> stats = new HashMap<>();
                stats.put(FIELD_TOTAL_FOCUS_MINUTES, totalFocusMinutes);
                stats.put(FIELD_AVERAGE_FOCUS_SCORE, averageFocusScore);
                stats.put(FIELD_OVERALL_SCORE, overallScore);
                stats.put(FIELD_TOTAL_SESSIONS, totalSessions);
                statsReference.updateChildren(stats);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });
    }

    private int readIntValue(DataSnapshot snapshot) {
        Object value = snapshot.getValue();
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

    private void updateLocalFocusCounters(int sessionMinutes) {
        long todayStart = getStartOfDayMillis();
        long storedDay = sharedPreferences.getLong(PREF_TODAY_FOCUS_DATE, 0L);
        int currentTodayMinutes = storedDay == todayStart
                ? sharedPreferences.getInt(PREF_TODAY_FOCUS_MINUTES, 0)
                : 0;
        int currentTotalMinutes = sharedPreferences.getInt(PREF_TOTAL_FOCUS_MINUTES, 0);

        sharedPreferences.edit()
                .putLong(PREF_TODAY_FOCUS_DATE, todayStart)
                .putInt(PREF_TODAY_FOCUS_MINUTES, currentTodayMinutes + sessionMinutes)
                .putInt(PREF_TOTAL_FOCUS_MINUTES, currentTotalMinutes + sessionMinutes)
                .apply();
    }

    private long getStartOfDayMillis() {
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        calendar.set(java.util.Calendar.HOUR_OF_DAY, 0);
        calendar.set(java.util.Calendar.MINUTE, 0);
        calendar.set(java.util.Calendar.SECOND, 0);
        calendar.set(java.util.Calendar.MILLISECOND, 0);
        return calendar.getTimeInMillis();
    }

    private void updateTaskProgress(int sessionMinutes) {
        if (sessionMinutes <= 0 || currentUserId == null || TextUtils.isEmpty(currentTaskId)) {
            return;
        }

        databaseReference.child(NODE_USERS)
                .child(currentUserId)
                .child(NODE_TASKS)
                .child(currentTaskId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        Integer totalMinutes = snapshot.child(FIELD_TOTAL_MINUTES).getValue(Integer.class);
                        if (totalMinutes == null) {
                            totalMinutes = snapshot.child(FIELD_DURATION_MINUTES).getValue(Integer.class);
                        }
                        if (totalMinutes == null) {
                            totalMinutes = currentTaskTotalMinutes;
                        }

                        Integer focused = snapshot.child(FIELD_COMPLETED_MINUTES).getValue(Integer.class);
                        if (focused == null) {
                            focused = snapshot.child(FIELD_FOCUSED_MINUTES).getValue(Integer.class);
                        }
                        int updatedFocused = (focused != null ? focused : baseFocusedMinutes) + sessionMinutes;
                        boolean completed = updatedFocused >= totalMinutes;

                        snapshot.getRef().child(FIELD_NAME).setValue(currentTaskTitle);
                        snapshot.getRef().child(FIELD_TITLE).setValue(currentTaskTitle);
                        snapshot.getRef().child(FIELD_TOTAL_MINUTES).setValue(totalMinutes);
                        snapshot.getRef().child(FIELD_DURATION_MINUTES).setValue(totalMinutes);
                        snapshot.getRef().child(FIELD_COMPLETED_MINUTES).setValue(updatedFocused);
                        snapshot.getRef().child(FIELD_FOCUSED_MINUTES).setValue(updatedFocused);
                        snapshot.getRef().child(FIELD_IS_COMPLETED).setValue(completed);
                        snapshot.getRef().child(FIELD_COMPLETED).setValue(completed);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(FocusSessionActivity.this, getString(R.string.task_progress_save_failed), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void saveActiveFocusSession(boolean running, boolean pausedByUser) {
        long now = System.currentTimeMillis();
        sharedPreferences.edit()
                .putString(PREF_ACTIVE_TASK_ID, currentTaskId)
                .putString(PREF_ACTIVE_TASK_TITLE, currentTaskTitle)
                .putInt(PREF_ACTIVE_TASK_TOTAL_MINUTES, currentTaskTotalMinutes)
                .putLong(PREF_ACTIVE_TASK_REMAINING_MILLIS, remainingFocusTimeInMilliseconds)
                .putBoolean(PREF_ACTIVE_TASK_IS_RUNNING, running)
                .putLong(PREF_ACTIVE_TASK_STARTED_AT, running ? now : sharedPreferences.getLong(PREF_ACTIVE_TASK_STARTED_AT, now))
                .putLong(PREF_ACTIVE_TASK_LAST_PAUSED_AT, pausedByUser ? now : sharedPreferences.getLong(PREF_ACTIVE_TASK_LAST_PAUSED_AT, 0L))
                .putString(PREF_SELECTED_SOUND_KEY, selectedSoundKey)
                .putString(PREF_SELECTED_SOUND_NAME, selectedSoundName)
                .apply();

        if (currentUserId == null) {
            return;
        }

        HashMap<String, Object> values = new HashMap<>();
        values.put(FIELD_TASK_ID, currentTaskId);
        values.put(FIELD_TASK_TITLE, currentTaskTitle);
        values.put(FIELD_TOTAL_MINUTES, currentTaskTotalMinutes);
        values.put(FIELD_REMAINING_MILLIS, remainingFocusTimeInMilliseconds);
        values.put(FIELD_IS_RUNNING, running);
        values.put(FIELD_STARTED_AT, running ? now : sharedPreferences.getLong(PREF_ACTIVE_TASK_STARTED_AT, now));
        values.put(FIELD_LAST_PAUSED_AT, pausedByUser ? now : sharedPreferences.getLong(PREF_ACTIVE_TASK_LAST_PAUSED_AT, 0L));
        values.put(FIELD_SELECTED_SOUND_KEY, selectedSoundKey);
        values.put(FIELD_SELECTED_SOUND_NAME, selectedSoundName);

        databaseReference.child(NODE_USERS)
                .child(currentUserId)
                .child(NODE_ACTIVE_FOCUS_SESSION)
                .setValue(values);
    }

    private void clearActiveFocusSession() {
        sharedPreferences.edit()
                .remove(PREF_ACTIVE_TASK_ID)
                .remove(PREF_ACTIVE_TASK_TITLE)
                .remove(PREF_ACTIVE_TASK_TOTAL_MINUTES)
                .remove(PREF_ACTIVE_TASK_REMAINING_MILLIS)
                .remove(PREF_ACTIVE_TASK_IS_RUNNING)
                .remove(PREF_ACTIVE_TASK_STARTED_AT)
                .remove(PREF_ACTIVE_TASK_LAST_PAUSED_AT)
                .apply();

        if (currentUserId != null) {
            databaseReference.child(NODE_USERS)
                    .child(currentUserId)
                    .child(NODE_ACTIVE_FOCUS_SESSION)
                    .removeValue();
        }
    }

    private void checkStudyZoneStatus() {
        if (StudyZoneHelper.isDemoAlwaysInStudyZone(sharedPreferences)) {
            lastKnownLocation = null;
            persistZenMode(true);
            return;
        }

        lastKnownLocation = resolveCurrentLocation();
        if (!StudyZoneHelper.hasExactCoordinates() || lastKnownLocation == null) {
            zenModeActive = false;
            persistZenMode(false);
            return;
        }

        Float distance = StudyZoneHelper.getDistanceMeters(lastKnownLocation);
        zenModeActive = distance != null && distance <= studyZoneRadius;
        persistZenMode(zenModeActive);
    }

    private void persistZenMode(boolean active) {
        zenModeActive = active;
        sharedPreferences.edit().putBoolean(StudyZoneHelper.PREF_ZEN_MODE_ACTIVE, active).apply();
        if (currentUserId == null) {
            return;
        }

        HashMap<String, Object> values = new HashMap<>();
        values.put(FIELD_ZEN_MODE, active);
        values.put(FIELD_STUDY_ZONE_RADIUS, studyZoneRadius);
        databaseReference.child(NODE_USERS)
                .child(currentUserId)
                .child(NODE_SETTINGS)
                .updateChildren(values);
    }

    private Location resolveCurrentLocation() {
        if (!hasLocationPermission() || locationManager == null) {
            return null;
        }
        try {
            Location location = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
            if (location == null) {
                location = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
            }
            return location;
        } catch (SecurityException exception) {
            return null;
        }
    }

    private void updateAllUi() {
        updateTimerUi();
        updateTaskUi();
        updateSelectedSoundUi();
        updateZenModeStatusUi();
        updateLightUi();
        updateNoiseUiState();
        updateStudyZoneCard();
        updateWarnings();
    }

    private void updateTimerUi() {
        long minutes = remainingFocusTimeInMilliseconds / 60000L;
        long seconds = (remainingFocusTimeInMilliseconds / 1000L) % 60L;
        textViewTimerValue.setText(getString(R.string.timer_format, minutes, seconds));
        textViewTimerDurationValue.setText(getString(R.string.timer_duration_format, totalFocusTimeInMilliseconds / 60000L));

        if (remainingFocusTimeInMilliseconds <= 0L) {
            textViewSessionState.setText(getString(R.string.focus_session_stopped));
        } else if (isTimerRunning) {
            textViewSessionState.setText(getString(R.string.focus_session_running));
        } else {
            textViewSessionState.setText(getString(R.string.focus_session_paused));
        }
    }

    private void updateTaskUi() {
        if (TextUtils.isEmpty(currentTaskTitle)) {
            currentTaskTitle = getString(R.string.focus_task_default_title);
        }
        textViewTaskName.setText(currentTaskTitle);
        textViewTaskStatus.setText(getString(R.string.focus_task_status_default));

        int goalMinutes = Math.max(currentTaskTotalMinutes, (int) (totalFocusTimeInMilliseconds / 60000L));
        int sessionRemainingRounded = (int) Math.max((remainingFocusTimeInMilliseconds + 59999L) / 60000L, 0L);
        int sessionCompleted = Math.max((int) (totalFocusTimeInMilliseconds / 60000L) - sessionRemainingRounded, 0);
        int focusedMinutes = TextUtils.isEmpty(currentTaskId) ? sessionCompleted : Math.min(baseFocusedMinutes + sessionCompleted, goalMinutes);
        int remainingMinutes = Math.max(goalMinutes - focusedMinutes, 0);

        textViewTaskGoal.setText(getString(R.string.focus_task_goal_label, goalMinutes));
        textViewTaskFocused.setText(getString(R.string.focus_task_focused_label, focusedMinutes));
        textViewTaskRemaining.setText(getString(R.string.focus_task_remaining_label, remainingMinutes));
    }

    private void updateSelectedSoundUi() {
        if (TextUtils.isEmpty(selectedSoundName)) {
            textViewSelectedSound.setText(getString(R.string.focus_sound_default));
        } else {
            textViewSelectedSound.setText(getString(R.string.focus_selected_sound_format, selectedSoundName));
        }

        if (TextUtils.isEmpty(candidateSoundName)) {
            textViewSoundCandidate.setText(getString(R.string.focus_selector_hint));
        } else {
            textViewSoundCandidate.setText(getString(R.string.focus_sound_format, candidateSoundName));
        }
        updateSoundChipSelection();
    }

    private void updateZenModeStatusUi() {
        if (textViewZenModeStatus == null) {
            return;
        }

        boolean zenEnabled = sharedPreferences.getBoolean(StudyZoneHelper.PREF_ZEN_MODE_ENABLED, false);
        if (!zenEnabled) {
            textViewZenModeStatus.setText(getString(R.string.focus_zen_mode_disabled));
        } else if (hasDndPolicyAccess()) {
            textViewZenModeStatus.setText(getString(R.string.focus_zen_mode_active));
        } else {
            textViewZenModeStatus.setText(getString(R.string.focus_zen_mode_permission_required));
        }
    }

    private void updateSoundChipSelection() {
        for (int chipId : soundChipIds) {
            View chip = findViewById(chipId);
            if (chip == null) {
                continue;
            }
            String key = getSoundKeyForChip(chipId);
            boolean selected = key != null && key.equals(candidateSoundKey) && findSoundOption(key) != null;
            chip.setAlpha(selected ? 1f : 0.55f);
            chip.setSelected(selected);
        }
    }

    private String getSoundKeyForChip(int chipId) {
        if (chipId == R.id.chip_focus_sound_rain) {
            return "rain";
        }
        if (chipId == R.id.chip_focus_sound_forest) {
            return "forest";
        }
        if (chipId == R.id.chip_focus_sound_cafe) {
            return "cafe";
        }
        if (chipId == R.id.chip_focus_sound_waves) {
            return "waves";
        }
        if (chipId == R.id.chip_focus_sound_coffee) {
            return "coffee";
        }
        if (chipId == R.id.chip_focus_sound_fireplace) {
            return "fireplace";
        }
        return null;
    }

    private void updateLightUi() {
        if (latestLightValue < 0f) {
            if (isCameraFallbackRunning) {
                textViewLightValue.setText(getString(R.string.focus_estimated_lux_format, 0f));
                textViewLightStatus.setText(getString(R.string.focus_light_mode_camera));
                textViewLightWarning.setText(getString(R.string.focus_brightness_format, 0));
            } else if (lightSensor != null) {
                textViewLightValue.setText(getString(R.string.light_sensor_loading));
                textViewLightStatus.setText(getString(R.string.focus_light_mode_sensor));
                textViewLightWarning.setText(getString(R.string.focus_study_zone_status_checking));
            } else {
                textViewLightValue.setText(getString(R.string.light_sensor_unavailable));
                textViewLightStatus.setText(getString(R.string.focus_camera_permission_required));
                textViewLightWarning.setText(getString(R.string.focus_warning_sensor_missing));
            }
            return;
        }

        textViewLightValue.setText(getString(R.string.focus_estimated_lux_format, latestLightValue));
        if (isCameraFallbackRunning) {
            textViewLightStatus.setText(getString(R.string.focus_light_mode_camera));
            textViewLightWarning.setText(getString(R.string.focus_brightness_format, Math.max(latestBrightnessValue, 0)));
        } else {
            textViewLightStatus.setText(getString(R.string.focus_light_mode_sensor));
        }

        if (latestLightValue < lightLowThreshold) {
            textViewLightStatus.setText(
                    (isCameraFallbackRunning ? getString(R.string.focus_light_mode_camera) : getString(R.string.focus_light_mode_sensor))
                            + " - " + getString(R.string.focus_light_dim)
            );
            textViewLightWarning.setText(getString(R.string.light_warning_low));
        } else if (latestLightValue > lightHighThreshold) {
            textViewLightStatus.setText(
                    (isCameraFallbackRunning ? getString(R.string.focus_light_mode_camera) : getString(R.string.focus_light_mode_sensor))
                            + " - " + getString(R.string.focus_light_bright)
            );
            textViewLightWarning.setText(getString(R.string.focus_light_bright));
        } else {
            textViewLightStatus.setText(
                    (isCameraFallbackRunning ? getString(R.string.focus_light_mode_camera) : getString(R.string.focus_light_mode_sensor))
                            + " - " + getString(R.string.focus_light_good)
            );
            if (!isCameraFallbackRunning) {
                textViewLightWarning.setText(getString(R.string.focus_warning_none));
            }
        }
    }

    private void updateNoiseUiState() {
        if (latestNoiseValue < 0f) {
            textViewNoiseValue.setText(getString(R.string.microphone_idle_message));
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                textViewNoiseStatus.setText(getString(R.string.focus_noise_idle));
            } else {
                textViewNoiseStatus.setText(getString(R.string.microphone_permission_needed));
            }
            textViewNoiseWarning.setText(getString(R.string.focus_warning_none));
        }
    }

    private void updateStudyZoneCard() {
        if (StudyZoneHelper.isDemoAlwaysInStudyZone(sharedPreferences)) {
            textViewStudyZoneStatus.setText(getString(R.string.study_zone_active_college));
            textViewStudyZoneDetail.setText(getString(R.string.study_zone_demo_detail));
            return;
        }

        if (!hasLocationPermission()) {
            textViewStudyZoneStatus.setText(getString(R.string.focus_permission_location_needed));
            textViewStudyZoneDetail.setText(getString(R.string.focus_study_zone_name));
            return;
        }

        if (!StudyZoneHelper.hasExactCoordinates()) {
            textViewStudyZoneStatus.setText(zenModeActive ? getString(R.string.focus_zen_mode_active) : getString(R.string.focus_zen_mode_inactive));
            textViewStudyZoneDetail.setText(getString(R.string.focus_study_zone_waiting_coordinates));
            return;
        }

        if (lastKnownLocation == null) {
            textViewStudyZoneStatus.setText(getString(R.string.focus_study_zone_status_checking));
            textViewStudyZoneDetail.setText(getString(R.string.focus_study_zone_name));
            return;
        }

        Float distance = StudyZoneHelper.getDistanceMeters(lastKnownLocation);
        boolean inZone = distance != null && distance <= studyZoneRadius;
        textViewStudyZoneStatus.setText(getString(
                inZone ? R.string.focus_study_zone_active : R.string.focus_study_zone_outside
        ));
        textViewStudyZoneDetail.setText(distance == null
                ? getString(R.string.focus_study_zone_name)
                : getString(R.string.map_distance_format, distance));
    }

    private void updateWarnings() {
        List<String> warnings = new ArrayList<>();

        if (latestLightValue >= 0f && latestLightValue < lightLowThreshold) {
            warnings.add(getString(R.string.light_warning_low));
        } else if (latestLightValue > lightHighThreshold) {
            warnings.add(getString(R.string.focus_light_bright));
        } else if (lightSensor == null && ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            warnings.add(getString(R.string.focus_camera_permission_required));
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            warnings.add(getString(R.string.focus_warning_audio_permission));
        } else if (latestNoiseValue > noiseThreshold) {
            warnings.add(getString(R.string.focus_noise_threshold_warning));
        }

        if (!StudyZoneHelper.isDemoAlwaysInStudyZone(sharedPreferences) && !hasLocationPermission()) {
            warnings.add(getString(R.string.focus_warning_location_permission));
        }

        if (sharedPreferences.getBoolean(StudyZoneHelper.PREF_ZEN_MODE_ENABLED, false) && !hasDndPolicyAccess()) {
            warnings.add(getString(R.string.focus_warning_notification_policy));
        }

        if (warnings.isEmpty()) {
            cardWarnings.setVisibility(View.GONE);
            textViewWarningText.setText(getString(R.string.focus_warning_none));
            return;
        }

        cardWarnings.setVisibility(View.VISIBLE);
        StringBuilder builder = new StringBuilder();
        for (int index = 0; index < warnings.size(); index++) {
            if (index > 0) {
                builder.append('\n');
            }
            builder.append(warnings.get(index));
        }
        textViewWarningText.setText(builder.toString());
    }

    private void requestLocationPermission() {
        ActivityCompat.requestPermissions(
                this,
                new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION},
                REQUEST_LOCATION_PERMISSION
        );
    }

    private boolean hasLocationPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    private void openMapActivity() {
        startActivity(new Intent(this, MapActivity.class));
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() != Sensor.TYPE_LIGHT) {
            return;
        }

        latestBrightnessValue = -1;
        latestLightValue = event.values[0];
        hasLightReading = true;
        totalLightValue += latestLightValue;
        lightReadingCount++;
        updateLightUi();
        updateWarnings();
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }

    @Override
    protected void onResume() {
        super.onResume();
        BottomNavHelper.setupBottomNav(this, R.id.nav_focus_item);
        loadEnvironmentThresholds();
        updateAllUi();
        if (shouldResumeRunningSessionOnResume && remainingFocusTimeInMilliseconds > 0L) {
            shouldResumeRunningSessionOnResume = false;
            if (sharedPreferences.getBoolean(StudyZoneHelper.PREF_ZEN_MODE_ENABLED, false) && hasDndPolicyAccess()) {
                applyZenModeForFocusIfEnabled();
            }
            startCountdown();
            startAmbientSound();
            startMonitoring();
            updateAllUi();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        stopPreviewSound();
        stopMonitoring();
        if (isTimerRunning) {
            cancelCountDown();
            shouldResumeRunningSessionOnResume = true;
            pauseAmbientSound();
            saveActiveFocusSession(true, false);
        } else {
            saveActiveFocusSession(false, true);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        cancelCountDown();
        stopMonitoring();
        restoreDndIfNeeded();
        releaseAmbientPlayer();
        releasePreviewPlayer();
        if (timerStartPlayer != null) {
            timerStartPlayer.release();
            timerStartPlayer = null;
        }
        if (timerCompletePlayer != null) {
            timerCompletePlayer.release();
            timerCompletePlayer = null;
        }
    }

    private void cancelCountDown() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
            countDownTimer = null;
        }
    }

    private SoundOption findSoundOption(String key) {
        if (TextUtils.isEmpty(key)) {
            return null;
        }
        for (SoundOption option : soundOptions) {
            if (key.equals(option.key)) {
                return option;
            }
        }
        return null;
    }

    private int getSoundResourceId(String soundKey) {
        if (TextUtils.isEmpty(soundKey)) {
            return 0;
        }
        switch (soundKey) {
            case "rain":
                return R.raw.ambient_rain;
            case "forest":
                return R.raw.ambient_forest;
            case "cafe":
                return R.raw.ambient_cafe;
            case "waves":
                return R.raw.ambient_ocean;
            case "coffee":
                return R.raw.ambient_pure_white;
            case "fireplace":
                return R.raw.ambient_bonfire;
            default:
                return 0;
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_RECORD_AUDIO_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startNoiseMonitoringIfAllowed();
            } else {
                textViewNoiseStatus.setText(getString(R.string.noise_microphone_required));
                Toast.makeText(this, getString(R.string.noise_microphone_required), Toast.LENGTH_SHORT).show();
                updateWarnings();
            }
            return;
        }

        if (requestCode == REQUEST_LOCATION_PERMISSION) {
            checkStudyZoneStatus();
            if (hasLocationPermission()) {
                openMapActivity();
            }
            updateWarnings();
            return;
        }

        if (requestCode == REQUEST_CAMERA_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                if (cameraStartRequested) {
                    startCameraFallback();
                }
            } else {
                textViewLightStatus.setText(getString(R.string.focus_camera_permission_required));
                Toast.makeText(this, getString(R.string.focus_camera_permission_required), Toast.LENGTH_SHORT).show();
            }
            updateWarnings();
            return;
        }

        if (requestCode == REQUEST_NOTIFICATIONS_PERMISSION) {
            updateWarnings();
        }
    }

    private static final class SoundOption {
        final String key;
        final String name;
        final int iconResId;
        final int rawResId;

        SoundOption(String key, String name, int iconResId, int rawResId) {
            this.key = key;
            this.name = name;
            this.iconResId = iconResId;
            this.rawResId = rawResId;
        }
    }

    private static final class SessionResult {
        final int durationMinutes;
        final float averageLux;
        final float averageNoise;
        final int focusScore;

        SessionResult(int durationMinutes, float averageLux, float averageNoise, int focusScore) {
            this.durationMinutes = durationMinutes;
            this.averageLux = averageLux;
            this.averageNoise = averageNoise;
            this.focusScore = focusScore;
        }
    }
}
