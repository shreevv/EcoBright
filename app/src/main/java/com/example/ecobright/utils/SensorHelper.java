package com.example.ecobright.utils;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;

/*
 * SensorHelper handles:
 * 1. Light sensor readings (Lumineye)
 * 2. Callback-based updates
 * 3. Clean lifecycle handling
 *
 * Used in:
 * - FocusSessionActivity
 * - Future environment analytics
 */

public class SensorHelper implements SensorEventListener {

    private SensorManager sensorManagerInstance;
    private Sensor lightSensorInstance;

    private LightSensorCallback lightSensorCallbackInterface;

    private float latestLightValue = 0;

    /*
     * Interface for sending data back to Activity
     */
    public interface LightSensorCallback {
        void onLightValueChanged(float lightValue);
    }

    public SensorHelper(Context context, LightSensorCallback callback) {

        this.lightSensorCallbackInterface = callback;

        sensorManagerInstance = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);

        if (sensorManagerInstance != null) {
            lightSensorInstance = sensorManagerInstance.getDefaultSensor(Sensor.TYPE_LIGHT);
        }
    }

    /*
     * Start listening to sensor
     */
    public void startListeningToLightSensor() {

        if (sensorManagerInstance != null && lightSensorInstance != null) {

            sensorManagerInstance.registerListener(
                    this,
                    lightSensorInstance,
                    SensorManager.SENSOR_DELAY_NORMAL
            );
        }
    }

    /*
     * Stop listening
     */
    public void stopListeningToLightSensor() {

        if (sensorManagerInstance != null) {
            sensorManagerInstance.unregisterListener(this);
        }
    }

    /*
     * Called when sensor value changes
     */
    @Override
    public void onSensorChanged(SensorEvent event) {

        if (event.sensor.getType() == Sensor.TYPE_LIGHT) {

            latestLightValue = event.values[0];

            if (lightSensorCallbackInterface != null) {
                lightSensorCallbackInterface.onLightValueChanged(latestLightValue);
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Not needed for this project
    }

    /*
     * Helper: classify light level (used in UI)
     */
    public String getLightConditionCategory(float luxValue) {

        if (luxValue < 100) {
            return "LOW";
        } else if (luxValue > 700) {
            return "HIGH";
        } else {
            return "GOOD";
        }
    }

    /*
     * Getter for latest value
     */
    public float getLatestLightValue() {
        return latestLightValue;
    }
}