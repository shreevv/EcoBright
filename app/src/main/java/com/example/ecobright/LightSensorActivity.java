package com.example.ecobright;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Locale;

public class LightSensorActivity extends AppCompatActivity implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor lightSensor;
    private TextView textViewLuxValue;
    private TextView textViewStatus;
    private DatabaseReference firebaseDatabaseReference;
    private String currentUserId;
    private long lastSavedLightLogAt;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_light_sensor);

        textViewLuxValue = findViewById(R.id.tv_light_sensor_value);
        textViewStatus = findViewById(R.id.tv_light_sensor_status);
        firebaseDatabaseReference = FirebaseDatabase.getInstance().getReference();
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            currentUserId = currentUser.getUid();
        }

        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        if (sensorManager != null) {
            lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT);
        }

        if (lightSensor == null) {
            showUnavailableState();
        }
    }

    private void showUnavailableState() {
        textViewLuxValue.setText(getString(R.string.light_sensor_unavailable));
        textViewStatus.setText(getString(R.string.light_sensor_unavailable));
        Toast.makeText(this, getString(R.string.light_sensor_unavailable), Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (sensorManager != null && lightSensor != null) {
            sensorManager.registerListener(this, lightSensor, SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() != Sensor.TYPE_LIGHT) {
            return;
        }

        float luxValue = event.values[0];
        textViewLuxValue.setText(
                String.format(Locale.getDefault(), getString(R.string.lux_format), luxValue)
        );

        if (luxValue < 200f) {
            textViewStatus.setText(getString(R.string.light_warning_low));
        } else {
            textViewStatus.setText(getString(R.string.light_status_good));
        }

        saveLightLog(luxValue);
    }

    private void saveLightLog(float luxValue) {
        if (currentUserId == null || System.currentTimeMillis() - lastSavedLightLogAt < 15000L) {
            return;
        }

        String logId = firebaseDatabaseReference.child("users").child(currentUserId).child("environmentLogs").push().getKey();
        if (logId == null) {
            return;
        }

        HashMap<String, Object> values = new HashMap<>();
        values.put("lux", luxValue);
        values.put("noiseLevel", 0f);
        values.put("locationName", getString(R.string.default_location_name));
        values.put("timestamp", System.currentTimeMillis());

        firebaseDatabaseReference.child("users").child(currentUserId).child("environmentLogs").child(logId).setValue(values);
        lastSavedLightLogAt = System.currentTimeMillis();
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }
}
