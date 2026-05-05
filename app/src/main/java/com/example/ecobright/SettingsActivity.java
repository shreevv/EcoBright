package com.example.ecobright;

import android.Manifest;
import android.app.AlertDialog;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Switch;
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

import java.util.HashMap;

public class SettingsActivity extends AppCompatActivity {

    private static final int REQUEST_NOTIFICATION_PERMISSION = 5201;
    private static final String NODE_USERS = "users";
    private static final String NODE_SETTINGS = "settings";
    private static final String FIELD_NOTIFICATIONS = "notifications";
    private static final String FIELD_ZEN_MODE = "zenMode";
    private static final String FIELD_ZEN_MODE_ENABLED = "zenModeEnabled";
    private static final String FIELD_DEMO_ALWAYS_IN_STUDY_ZONE = "demoAlwaysInStudyZone";
    private static final String FIELD_SELECTED_SOUND_KEY = "selectedSoundKey";
    private static final String FIELD_SELECTED_SOUND_NAME = "selectedSoundName";
    private static final String FIELD_LIGHT_LOW_THRESHOLD = "lightLowThreshold";
    private static final String FIELD_LIGHT_HIGH_THRESHOLD = "lightHighThreshold";
    private static final String FIELD_NOISE_THRESHOLD = "noiseThreshold";
    private static final String FIELD_STUDY_ZONE_RADIUS = "studyZoneRadius";
    private static final String PREFS_FOCUS = "eco_bright_focus_prefs";
    private static final String PREF_SELECTED_SOUND_KEY = "selected_sound_key";
    private static final String PREF_SELECTED_SOUND_NAME = "selected_sound_name";

    private TextView textViewLightLowThreshold;
    private TextView textViewLightHighThreshold;
    private TextView textViewNoiseThreshold;
    private TextView textViewStudyZoneRadius;
    private TextView textViewNotifications;
    private TextView textViewSound;
    private View viewZenModeEnabled;
    private Switch switchZenMode;
    private Button buttonGrantDndPermission;
    private TextView textViewDemoStudyZone;
    private TextView textViewSync;

    private DatabaseReference firebaseDatabaseReference;
    private String currentUserId;
    private SharedPreferences sharedPreferences;
    private NotificationManager notificationManager;

    private int lightLowThreshold = StudyZoneHelper.DEFAULT_LIGHT_LOW_THRESHOLD;
    private int lightHighThreshold = StudyZoneHelper.DEFAULT_LIGHT_HIGH_THRESHOLD;
    private int noiseThreshold = StudyZoneHelper.DEFAULT_NOISE_THRESHOLD;
    private int studyZoneRadius = StudyZoneHelper.DEFAULT_STUDY_ZONE_RADIUS_METERS;
    private boolean notificationsEnabled = true;
    private boolean zenModeEnabled;
    private boolean demoAlwaysInStudyZone = true;
    private boolean isRenderingSettings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        firebaseDatabaseReference = FirebaseDatabase.getInstance().getReference();
        sharedPreferences = getSharedPreferences(PREFS_FOCUS, MODE_PRIVATE);
        notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        StudyZoneHelper.ensureDemoModeDefault(sharedPreferences);
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            currentUserId = currentUser.getUid();
        }

        bindViews();
        loadLocalSettings();
        setupClickListeners();
        loadSettingsFromFirebase();
        renderSettings();
    }

    private void bindViews() {
        textViewLightLowThreshold = findViewById(R.id.setting_light_low_threshold);
        textViewLightHighThreshold = findViewById(R.id.setting_light_high_threshold);
        textViewNoiseThreshold = findViewById(R.id.setting_noise_threshold);
        textViewStudyZoneRadius = findViewById(R.id.setting_study_zone_radius);
        textViewNotifications = findViewById(R.id.setting_notifications);
        textViewSound = findViewById(R.id.setting_visibility);
        viewZenModeEnabled = findViewById(R.id.setting_zen_mode_enabled);
        switchZenMode = findViewById(R.id.switch_zen_mode);
        buttonGrantDndPermission = findViewById(R.id.btn_grant_dnd_permission);
        textViewDemoStudyZone = findViewById(R.id.setting_demo_study_zone);
        textViewSync = findViewById(R.id.settings_sync_card);
    }

    private void loadLocalSettings() {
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
        zenModeEnabled = sharedPreferences.getBoolean(StudyZoneHelper.PREF_ZEN_MODE_ENABLED, false);
        demoAlwaysInStudyZone = StudyZoneHelper.isDemoAlwaysInStudyZone(sharedPreferences);
        sharedPreferences.edit()
                .putBoolean(StudyZoneHelper.PREF_DEMO_ALWAYS_IN_STUDY_ZONE, demoAlwaysInStudyZone)
                .apply();
    }

    private void setupClickListeners() {
        textViewLightLowThreshold.setOnClickListener(view -> showNumberInput(
                R.string.settings_light_low_title,
                lightLowThreshold,
                50,
                1000,
                value -> {
                    lightLowThreshold = value;
            if (lightLowThreshold >= lightHighThreshold) {
                lightHighThreshold = Math.min(lightLowThreshold + 100, 2000);
            }
            persistThresholds();
                }));

        textViewLightHighThreshold.setOnClickListener(view -> showNumberInput(
                R.string.settings_light_high_title,
                lightHighThreshold,
                300,
                3000,
                value -> {
                    lightHighThreshold = value;
            if (lightHighThreshold <= lightLowThreshold) {
                lightLowThreshold = Math.max(50, lightHighThreshold - 100);
            }
            persistThresholds();
                }));

        textViewNoiseThreshold.setOnClickListener(view -> showNumberInput(
                R.string.settings_noise_threshold_title,
                noiseThreshold,
                40,
                100,
                value -> {
                    noiseThreshold = value;
                    persistThresholds();
                }));

        textViewStudyZoneRadius.setOnClickListener(view -> showNumberInput(
                R.string.settings_study_zone_radius_title,
                studyZoneRadius,
                StudyZoneHelper.MIN_STUDY_ZONE_RADIUS_METERS,
                StudyZoneHelper.MAX_STUDY_ZONE_RADIUS_METERS,
                value -> {
                    studyZoneRadius = value;
                    persistThresholds();
                }));

        textViewNotifications.setOnClickListener(view -> {
            notificationsEnabled = !notificationsEnabled;
            if (notificationsEnabled) {
                requestNotificationPermissionIfNeeded();
            }
            persistThresholds();
        });

        textViewSound.setOnClickListener(view -> startActivity(new Intent(this, SoundLibraryActivity.class)));

        viewZenModeEnabled.setOnClickListener(view -> switchZenMode.setChecked(!switchZenMode.isChecked()));

        switchZenMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isRenderingSettings) {
                return;
            }
            zenModeEnabled = isChecked;
            persistThresholds();
            if (zenModeEnabled && !hasDndPolicyAccess()) {
                Toast.makeText(this, getString(R.string.zen_mode_dnd_access_message), Toast.LENGTH_LONG).show();
                openDndPolicyAccessSettings();
            }
        });

        buttonGrantDndPermission.setOnClickListener(view -> {
            if (!hasDndPolicyAccess()) {
                Toast.makeText(this, getString(R.string.zen_mode_dnd_access_message), Toast.LENGTH_LONG).show();
            }
            openDndPolicyAccessSettings();
        });

        textViewDemoStudyZone.setOnClickListener(view -> {
            demoAlwaysInStudyZone = !demoAlwaysInStudyZone;
            persistThresholds();
        });

        textViewSync.setOnClickListener(view -> persistThresholds());
    }

    private boolean hasDndPolicyAccess() {
        return notificationManager != null && notificationManager.isNotificationPolicyAccessGranted();
    }

    private void openDndPolicyAccessSettings() {
        try {
            startActivity(new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS));
        } catch (Exception exception) {
            Toast.makeText(this, getString(R.string.zen_mode_dnd_access_message), Toast.LENGTH_LONG).show();
        }
    }

    private void showNumberInput(int titleResId, int currentValue, int min, int max, NumberSaver saver) {
        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setText(String.valueOf(currentValue));
        input.setSelectAllOnFocus(true);

        new AlertDialog.Builder(this)
                .setTitle(titleResId)
                .setView(input)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    try {
                        int value = Integer.parseInt(input.getText().toString().trim());
                        if (value < min || value > max) {
                            Toast.makeText(this, getString(R.string.settings_value_range_format, min, max), Toast.LENGTH_SHORT).show();
                            return;
                        }
                        saver.save(value);
                    } catch (NumberFormatException exception) {
                        Toast.makeText(this, getString(R.string.error_task_duration_invalid), Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void loadSettingsFromFirebase() {
        if (currentUserId == null) {
            return;
        }

        firebaseDatabaseReference.child(NODE_USERS)
                .child(currentUserId)
                .child(NODE_SETTINGS)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        Integer remoteLow = snapshot.child(FIELD_LIGHT_LOW_THRESHOLD).getValue(Integer.class);
                        Integer remoteHigh = snapshot.child(FIELD_LIGHT_HIGH_THRESHOLD).getValue(Integer.class);
                        Integer remoteNoise = snapshot.child(FIELD_NOISE_THRESHOLD).getValue(Integer.class);
                        Integer remoteRadius = snapshot.child(FIELD_STUDY_ZONE_RADIUS).getValue(Integer.class);
                        Boolean remoteNotifications = snapshot.child(FIELD_NOTIFICATIONS).getValue(Boolean.class);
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
                        if (remoteNotifications != null) {
                            notificationsEnabled = remoteNotifications;
                        }
                        if (remoteZenEnabled != null) {
                            zenModeEnabled = remoteZenEnabled;
                        }
                        if (remoteDemo != null) {
                            demoAlwaysInStudyZone = remoteDemo;
                        }

                        saveLocalSettings();
                        renderSettings();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        renderSettings();
                    }
                });
    }

    private void saveLocalSettings() {
        sharedPreferences.edit()
                .putInt(StudyZoneHelper.PREF_LIGHT_LOW_THRESHOLD, lightLowThreshold)
                .putInt(StudyZoneHelper.PREF_LIGHT_HIGH_THRESHOLD, lightHighThreshold)
                .putInt(StudyZoneHelper.PREF_NOISE_THRESHOLD, noiseThreshold)
                .putInt(StudyZoneHelper.PREF_STUDY_ZONE_RADIUS, studyZoneRadius)
                .putBoolean(StudyZoneHelper.PREF_ZEN_MODE_ENABLED, zenModeEnabled)
                .putBoolean(StudyZoneHelper.PREF_DEMO_ALWAYS_IN_STUDY_ZONE, demoAlwaysInStudyZone)
                .apply();
    }

    private void persistThresholds() {
        saveLocalSettings();
        renderSettings();

        if (currentUserId == null) {
            Toast.makeText(this, getString(R.string.settings_threshold_saved), Toast.LENGTH_SHORT).show();
            return;
        }

        HashMap<String, Object> settings = new HashMap<>();
        settings.put(FIELD_LIGHT_LOW_THRESHOLD, lightLowThreshold);
        settings.put(FIELD_LIGHT_HIGH_THRESHOLD, lightHighThreshold);
        settings.put(FIELD_NOISE_THRESHOLD, noiseThreshold);
        settings.put(FIELD_STUDY_ZONE_RADIUS, studyZoneRadius);
        settings.put(FIELD_NOTIFICATIONS, notificationsEnabled);
        settings.put(FIELD_ZEN_MODE_ENABLED, zenModeEnabled);
        settings.put(FIELD_DEMO_ALWAYS_IN_STUDY_ZONE, demoAlwaysInStudyZone);
        settings.put(FIELD_ZEN_MODE, StudyZoneHelper.isDemoAlwaysInStudyZone(sharedPreferences));
        settings.put(FIELD_SELECTED_SOUND_KEY, sharedPreferences.getString(PREF_SELECTED_SOUND_KEY, null));
        settings.put(FIELD_SELECTED_SOUND_NAME, sharedPreferences.getString(PREF_SELECTED_SOUND_NAME, null));

        firebaseDatabaseReference.child(NODE_USERS)
                .child(currentUserId)
                .child(NODE_SETTINGS)
                .updateChildren(settings)
                .addOnSuccessListener(unused ->
                        Toast.makeText(SettingsActivity.this, getString(R.string.settings_threshold_saved), Toast.LENGTH_SHORT).show()
                );
    }

    private void renderSettings() {
        isRenderingSettings = true;
        textViewLightLowThreshold.setText(getString(R.string.settings_light_low_threshold_format, lightLowThreshold));
        textViewLightHighThreshold.setText(getString(R.string.settings_light_high_threshold_format, lightHighThreshold));
        textViewNoiseThreshold.setText(getString(R.string.settings_noise_threshold_format, noiseThreshold));
        textViewStudyZoneRadius.setText(getString(R.string.settings_study_zone_radius_format, studyZoneRadius));
        textViewNotifications.setText(getString(
                R.string.settings_notifications_format,
                getString(notificationsEnabled ? R.string.setting_enabled : R.string.setting_disabled)
        ));
        if (switchZenMode != null) {
            switchZenMode.setChecked(zenModeEnabled);
        }
        textViewDemoStudyZone.setText(getString(
                R.string.settings_demo_mode_format,
                getString(demoAlwaysInStudyZone ? R.string.setting_enabled : R.string.setting_disabled)
        ));
        textViewSound.setText(getString(
                R.string.settings_sound_format,
                getSelectedSoundName(
                        sharedPreferences.getString(PREF_SELECTED_SOUND_KEY, null),
                        sharedPreferences.getString(PREF_SELECTED_SOUND_NAME, null)
                )
        ));
        isRenderingSettings = false;
    }

    private String getSelectedSoundName(String soundKey, String storedName) {
        if (!TextUtils.isEmpty(storedName)) {
            return storedName;
        }
        if ("rain".equals(soundKey)) {
            return getString(R.string.sound_rain);
        }
        if ("forest".equals(soundKey)) {
            return getString(R.string.sound_forest);
        }
        if ("cafe".equals(soundKey)) {
            return getString(R.string.sound_cafe);
        }
        if ("waves".equals(soundKey)) {
            return getString(R.string.sound_ocean);
        }
        if ("fireplace".equals(soundKey)) {
            return getString(R.string.sound_bonfire);
        }
        if ("coffee".equals(soundKey)) {
            return getString(R.string.sound_white_noise);
        }
        return getString(R.string.main_sound_none);
    }

    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return;
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED) {
            return;
        }

        Toast.makeText(this, getString(R.string.permission_notifications_required), Toast.LENGTH_SHORT).show();
        ActivityCompat.requestPermissions(
                this,
                new String[]{Manifest.permission.POST_NOTIFICATIONS},
                REQUEST_NOTIFICATION_PERMISSION
        );
    }

    @Override
    protected void onResume() {
        super.onResume();
        BottomNavHelper.setupBottomNav(this, R.id.nav_settings_item);
        loadLocalSettings();
        renderSettings();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_NOTIFICATION_PERMISSION
                && (grantResults.length == 0 || grantResults[0] != PackageManager.PERMISSION_GRANTED)) {
            notificationsEnabled = false;
            renderSettings();
        }
    }

    private interface NumberSaver {
        void save(int value);
    }
}
