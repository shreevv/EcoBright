package com.example.ecobright;

import android.Manifest;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.os.Bundle;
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

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class MapActivity extends AppCompatActivity {

    private static final int REQUEST_LOCATION_PERMISSION = 5001;
    private static final String NODE_USERS = "users";
    private static final String NODE_ENVIRONMENT_LOGS = "environmentLogs";
    private static final String NODE_SETTINGS = "settings";
    private static final String FIELD_LUX = "lux";
    private static final String FIELD_NOISE_LEVEL = "noiseLevel";
    private static final String FIELD_LOCATION_NAME = "locationName";
    private static final String FIELD_ZEN_MODE = "zenMode";
    private static final String FIELD_STUDY_ZONE_RADIUS = "studyZoneRadius";
    private static final String PREFS_FOCUS = "eco_bright_focus_prefs";

    private TextView textViewStudyZoneName;
    private TextView textViewPermissionStatus;
    private TextView textViewLocationStatus;
    private TextView textViewDistanceStatus;
    private TextView textViewZenModeStatus;
    private TextView textViewMapLocationInfo;

    private DatabaseReference firebaseDatabaseReference;
    private SharedPreferences sharedPreferences;
    private String currentUserId;
    private LocationManager locationManager;
    private Location lastKnownLocation;
    private boolean zenModeActive;
    private int studyZoneRadius;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        firebaseDatabaseReference = FirebaseDatabase.getInstance().getReference();
        sharedPreferences = getSharedPreferences(PREFS_FOCUS, MODE_PRIVATE);
        StudyZoneHelper.ensureDemoModeDefault(sharedPreferences);
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            currentUserId = currentUser.getUid();
        }
        locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
        studyZoneRadius = StudyZoneHelper.getStudyZoneRadius(sharedPreferences);

        bindViews();
        setupActions();
        loadEnvironmentSummary();
        renderZoneSummary();
        if (StudyZoneHelper.isDemoAlwaysInStudyZone(sharedPreferences)) {
            applyDemoStudyZone();
        } else if (!hasLocationPermission()) {
            requestLocationPermission();
        } else {
            checkStudyZone();
        }
    }

    private void bindViews() {
        textViewStudyZoneName = findViewById(R.id.tv_map_study_zone_name);
        textViewPermissionStatus = findViewById(R.id.tv_map_permission_status);
        textViewLocationStatus = findViewById(R.id.tv_map_location_status);
        textViewDistanceStatus = findViewById(R.id.tv_map_distance_status);
        textViewZenModeStatus = findViewById(R.id.tv_map_zen_mode_status);
        textViewMapLocationInfo = findViewById(R.id.tv_map_location_info);
    }

    private void setupActions() {
        Button checkButton = findViewById(R.id.btn_map_check_study_zone);
        if (checkButton != null) {
            checkButton.setOnClickListener(view -> checkStudyZone());
        }
    }

    private void loadEnvironmentSummary() {
        if (currentUserId == null) {
            textViewMapLocationInfo.setText(getString(R.string.login_required_message));
            return;
        }

        firebaseDatabaseReference.child(NODE_USERS)
                .child(currentUserId)
                .child(NODE_ENVIRONMENT_LOGS)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        float totalLux = 0f;
                        float totalNoise = 0f;
                        int count = 0;
                        Map<String, float[]> byLocation = new HashMap<>();

                        for (DataSnapshot logSnapshot : snapshot.getChildren()) {
                            Float lux = logSnapshot.child(FIELD_LUX).getValue(Float.class);
                            Float noise = logSnapshot.child(FIELD_NOISE_LEVEL).getValue(Float.class);
                            String locationName = logSnapshot.child(FIELD_LOCATION_NAME).getValue(String.class);
                            if (lux == null || noise == null) {
                                continue;
                            }

                            totalLux += lux;
                            totalNoise += noise;
                            count++;

                            String key = locationName == null || locationName.trim().isEmpty()
                                    ? getString(R.string.default_location_name)
                                    : locationName;
                            float[] values = byLocation.containsKey(key)
                                    ? byLocation.get(key)
                                    : new float[]{0f, 0f, 0f};
                            values[0] += lux;
                            values[1] += noise;
                            values[2] += 1f;
                            byLocation.put(key, values);
                        }

                        if (count == 0) {
                            textViewMapLocationInfo.setText(getString(R.string.map_empty_logs_message));
                            return;
                        }

                        float averageLux = totalLux / count;
                        float averageNoise = totalNoise / count;
                        String bestLocationName = getBestLocationName(byLocation);
                        String bestEnvironmentText = getBestEnvironmentText(averageLux, averageNoise);
                        textViewMapLocationInfo.setText(getString(
                                R.string.map_summary_format,
                                bestLocationName,
                                averageLux,
                                averageNoise,
                                bestEnvironmentText
                        ));
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        textViewMapLocationInfo.setText(getString(R.string.analytics_load_failed));
                    }
                });
    }

    private void renderZoneSummary() {
        textViewStudyZoneName.setText(getString(R.string.map_study_zone_name_label, StudyZoneHelper.STUDY_ZONE_NAME));
        if (StudyZoneHelper.isDemoAlwaysInStudyZone(sharedPreferences)) {
            textViewPermissionStatus.setText(getString(
                    R.string.map_permission_status_format,
                    getString(R.string.map_permission_demo)
            ));
            textViewLocationStatus.setText(getString(
                    R.string.map_location_status_format,
                    getString(R.string.study_zone_active_college)
            ));
            textViewDistanceStatus.setText(getString(R.string.map_distance_demo));
            textViewZenModeStatus.setText(getString(
                    R.string.map_zen_mode_format,
                    getString(R.string.study_zone_active_college)
            ));
            return;
        }

        textViewPermissionStatus.setText(getString(
                R.string.map_permission_status_format,
                getString(hasLocationPermission() ? R.string.map_permission_granted : R.string.map_permission_missing)
        ));

        if (lastKnownLocation == null) {
            textViewLocationStatus.setText(getString(
                    R.string.map_location_status_format,
                    getString(R.string.map_location_waiting)
            ));
        } else {
            textViewLocationStatus.setText(getString(
                    R.string.map_location_status_format,
                    String.format(
                            Locale.getDefault(),
                            getString(R.string.map_current_location_format),
                            lastKnownLocation.getLatitude(),
                            lastKnownLocation.getLongitude()
                    )
            ));
        }

        if (!StudyZoneHelper.hasExactCoordinates()) {
            textViewDistanceStatus.setText(getString(R.string.map_coordinates_waiting));
        } else {
            Float distance = StudyZoneHelper.getDistanceMeters(lastKnownLocation);
            textViewDistanceStatus.setText(distance == null
                    ? getString(R.string.map_distance_unknown)
                    : getString(R.string.map_distance_format, distance));
        }

        textViewZenModeStatus.setText(getString(
                R.string.map_zen_mode_format,
                getString(zenModeActive ? R.string.focus_zen_mode_active : R.string.focus_zen_mode_inactive)
        ));
    }

    private void checkStudyZone() {
        if (StudyZoneHelper.isDemoAlwaysInStudyZone(sharedPreferences)) {
            applyDemoStudyZone();
            return;
        }

        if (!hasLocationPermission()) {
            requestLocationPermission();
            return;
        }

        lastKnownLocation = resolveCurrentLocation();
        updateZenModeState();
        renderZoneSummary();
    }

    private void updateZenModeState() {
        if (StudyZoneHelper.isDemoAlwaysInStudyZone(sharedPreferences)) {
            zenModeActive = true;
            persistZenMode(true);
            return;
        }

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
        sharedPreferences.edit().putBoolean(StudyZoneHelper.PREF_ZEN_MODE_ACTIVE, active).apply();

        if (currentUserId == null) {
            return;
        }

        HashMap<String, Object> settings = new HashMap<>();
        settings.put(FIELD_ZEN_MODE, active);
        settings.put(FIELD_STUDY_ZONE_RADIUS, studyZoneRadius);
        firebaseDatabaseReference.child(NODE_USERS)
                .child(currentUserId)
                .child(NODE_SETTINGS)
                .updateChildren(settings);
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

    private void requestLocationPermission() {
        if (StudyZoneHelper.isDemoAlwaysInStudyZone(sharedPreferences)) {
            applyDemoStudyZone();
            return;
        }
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

    private void applyDemoStudyZone() {
        lastKnownLocation = null;
        zenModeActive = true;
        persistZenMode(true);
        renderZoneSummary();
    }

    private String getBestLocationName(Map<String, float[]> byLocation) {
        String bestName = getString(R.string.default_location_name);
        double bestScore = Double.MAX_VALUE;

        for (Map.Entry<String, float[]> entry : byLocation.entrySet()) {
            float[] values = entry.getValue();
            float count = values[2] <= 0f ? 1f : values[2];
            float avgLux = values[0] / count;
            float avgNoise = values[1] / count;
            double score = Math.abs(avgLux - 350f) + avgNoise;
            if (score < bestScore) {
                bestScore = score;
                bestName = entry.getKey();
            }
        }

        return bestName;
    }

    private String getBestEnvironmentText(float averageLux, float averageNoise) {
        if (averageLux >= 250f && averageLux <= 500f && averageNoise < 45f) {
            return getString(R.string.map_environment_balanced);
        }
        if (averageLux > 500f && averageNoise < 40f) {
            return getString(R.string.map_environment_bright_quiet);
        }
        return getString(R.string.map_environment_dim_noisy);
    }

    @Override
    protected void onResume() {
        super.onResume();
        BottomNavHelper.setupBottomNav(this, R.id.nav_map_item);
        studyZoneRadius = StudyZoneHelper.getStudyZoneRadius(sharedPreferences);
        zenModeActive = StudyZoneHelper.isDemoAlwaysInStudyZone(sharedPreferences)
                || sharedPreferences.getBoolean(StudyZoneHelper.PREF_ZEN_MODE_ACTIVE, false);
        renderZoneSummary();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_LOCATION_PERMISSION) {
            if (hasLocationPermission()) {
                checkStudyZone();
            } else {
                Toast.makeText(this, getString(R.string.map_location_permission_denied), Toast.LENGTH_SHORT).show();
                renderZoneSummary();
            }
        }
    }
}
