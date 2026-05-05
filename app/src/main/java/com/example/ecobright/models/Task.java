package com.example.ecobright.models;

/*
 * This model represents a single task in Task Manager.
 * It is directly mapped to Firebase Realtime Database.
 */
public class Task {

    private String taskId;
    private String name;
    private String title;
    private String description;
    private boolean completed;
    private long createdAt;
    private int durationMinutes;
    private int focusedMinutes;

    /*
     * MUST: Empty constructor required for Firebase
     */
    public Task() {
    }

    /*
     * Parameterized constructor
     */
    public Task(String taskId,
                String title,
                String description,
                boolean completed,
                int durationMinutes,
                int focusedMinutes,
                long createdAt) {

        this.taskId = taskId;
        this.name = title;
        this.title = title;
        this.description = description;
        this.completed = completed;
        this.durationMinutes = durationMinutes;
        this.focusedMinutes = focusedMinutes;
        this.createdAt = createdAt;
    }

    public Task(String taskId,
                String title,
                int durationMinutes,
                int focusedMinutes,
                boolean completed,
                long createdAt) {

        this.taskId = taskId;
        this.name = title;
        this.title = title;
        this.durationMinutes = durationMinutes;
        this.focusedMinutes = focusedMinutes;
        this.completed = completed;
        this.createdAt = createdAt;
        this.description = "";
    }

    // -------- GETTERS --------

    public String getTaskId() {
        return taskId;
    }

    public String getTitle() {
        return title != null ? title : name;
    }

    public String getName() {
        return name != null ? name : title;
    }

    public String getDescription() {
        return description;
    }

    public boolean isCompleted() {
        return completed;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public int getFocusedMinutes() {
        return focusedMinutes;
    }

    public int getRemainingMinutes() {
        int remainingMinutes = durationMinutes - focusedMinutes;
        return Math.max(remainingMinutes, 0);
    }

    // -------- SETTERS --------

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public void setTitle(String title) {
        this.title = title;
        this.name = title;
    }

    public void setName(String name) {
        this.name = name;
        if (title == null) {
            this.title = name;
        }
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public void setFocusedMinutes(int focusedMinutes) {
        this.focusedMinutes = focusedMinutes;
    }
}
