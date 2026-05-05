package com.example.ecobright.models;

/*
 * Model representing a user achievement.
 * Fully compatible with Firebase Realtime Database.
 *
 * Example achievements:
 * - 50 hours focus
 * - 5 days streak
 * - Task completion milestones
 */
public class Achievement {

    private String achievementId;
    private String title;
    private String description;

    private int iconResourceId;

    private boolean completed;
    private int progressValue;
    private int targetValue;

    private long achievedAtTimestamp;

    /*
     * REQUIRED empty constructor for Firebase mapping
     */
    public Achievement() {
    }

    /*
     * Full constructor
     */
    public Achievement(String achievementId,
                       String title,
                       String description,
                       int iconResourceId,
                       boolean completed,
                       int progressValue,
                       int targetValue,
                       long achievedAtTimestamp) {

        this.achievementId = achievementId;
        this.title = title;
        this.description = description;
        this.iconResourceId = iconResourceId;
        this.completed = completed;
        this.progressValue = progressValue;
        this.targetValue = targetValue;
        this.achievedAtTimestamp = achievedAtTimestamp;
    }

    // -------- GETTERS --------

    public String getAchievementId() {
        return achievementId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public int getIconResourceId() {
        return iconResourceId;
    }

    public boolean isCompleted() {
        return completed;
    }

    public int getProgressValue() {
        return progressValue;
    }

    public int getTargetValue() {
        return targetValue;
    }

    public long getAchievedAtTimestamp() {
        return achievedAtTimestamp;
    }

    /*
     * Helper method for adapter (used in row_achievement.xml)
     * Returns "progress/target" format string
     */
    public String getProgressText() {
        return progressValue + "/" + targetValue;
    }

    // -------- SETTERS --------

    public void setAchievementId(String achievementId) {
        this.achievementId = achievementId;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setIconResourceId(int iconResourceId) {
        this.iconResourceId = iconResourceId;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public void setProgressValue(int progressValue) {
        this.progressValue = progressValue;
    }

    public void setTargetValue(int targetValue) {
        this.targetValue = targetValue;
    }

    public void setAchievedAtTimestamp(long achievedAtTimestamp) {
        this.achievedAtTimestamp = achievedAtTimestamp;
    }
}