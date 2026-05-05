package com.example.ecobright.models;

/*
 * This model represents one completed focus session.
 *
 * It is saved inside Firebase at:
 *
 * users
 *   userId
 *     focusSessions
 *       sessionId
 *
 * Firebase needs:
 * 1. Empty constructor
 * 2. Public getters and setters
 */
public class FocusSession {

    private String sessionId;

    private int durationMinutes;
    private int deepFocusMinutes;
    private int interruptions;

    private float avgLux;
    private float avgNoise;

    private long date;

    /*
     * Empty constructor required by Firebase Realtime Database.
     */
    public FocusSession() {
    }

    /*
     * Full constructor used when creating a completed session object.
     */
    public FocusSession(String sessionId,
                        int durationMinutes,
                        int deepFocusMinutes,
                        int interruptions,
                        float avgLux,
                        float avgNoise,
                        long date) {

        this.sessionId = sessionId;
        this.durationMinutes = durationMinutes;
        this.deepFocusMinutes = deepFocusMinutes;
        this.interruptions = interruptions;
        this.avgLux = avgLux;
        this.avgNoise = avgNoise;
        this.date = date;
    }

    public String getSessionId() {
        return sessionId;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public int getDeepFocusMinutes() {
        return deepFocusMinutes;
    }

    public int getInterruptions() {
        return interruptions;
    }

    public float getAvgLux() {
        return avgLux;
    }

    public float getAvgNoise() {
        return avgNoise;
    }

    public long getDate() {
        return date;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public void setDeepFocusMinutes(int deepFocusMinutes) {
        this.deepFocusMinutes = deepFocusMinutes;
    }

    public void setInterruptions(int interruptions) {
        this.interruptions = interruptions;
    }

    public void setAvgLux(float avgLux) {
        this.avgLux = avgLux;
    }

    public void setAvgNoise(float avgNoise) {
        this.avgNoise = avgNoise;
    }

    public void setDate(long date) {
        this.date = date;
    }
}