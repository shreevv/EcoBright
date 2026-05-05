package com.example.ecobright.models;

/*
 * This model represents one environment reading.
 *
 * It stores light and noise information for analytics and focus map.
 *
 * Firebase path:
 *
 * users
 *   userId
 *     environmentLogs
 *       logId
 */
public class EnvironmentLog {

    private String logId;

    private float lux;
    private float noiseLevel;

    private String locationName;
    private long timestamp;

    /*
     * Empty constructor required by Firebase.
     */
    public EnvironmentLog() {
    }

    /*
     * Full constructor for creating an environment log.
     */
    public EnvironmentLog(String logId,
                          float lux,
                          float noiseLevel,
                          String locationName,
                          long timestamp) {

        this.logId = logId;
        this.lux = lux;
        this.noiseLevel = noiseLevel;
        this.locationName = locationName;
        this.timestamp = timestamp;
    }

    public String getLogId() {
        return logId;
    }

    public float getLux() {
        return lux;
    }

    public float getNoiseLevel() {
        return noiseLevel;
    }

    public String getLocationName() {
        return locationName;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setLogId(String logId) {
        this.logId = logId;
    }

    public void setLux(float lux) {
        this.lux = lux;
    }

    public void setNoiseLevel(float noiseLevel) {
        this.noiseLevel = noiseLevel;
    }

    public void setLocationName(String locationName) {
        this.locationName = locationName;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}