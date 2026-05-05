package com.example.ecobright.models;

/*
 * Model representing a single setting row.
 * Used in Settings screen with toggle switches.
 *
 * Example:
 * - Notifications ON/OFF
 * - Zen Mode ON/OFF
 */
public class SettingItem {

    private String title;
    private String subtitle;

    private int iconResourceId;
    private boolean enabled;

    private String firebaseKeyName;

    /*
     * Required empty constructor for Firebase compatibility
     */
    public SettingItem() {
    }

    /*
     * Constructor for basic usage
     */
    public SettingItem(String title,
                       String subtitle,
                       int iconResourceId,
                       boolean enabled,
                       String firebaseKeyName) {

        this.title = title;
        this.subtitle = subtitle;
        this.iconResourceId = iconResourceId;
        this.enabled = enabled;
        this.firebaseKeyName = firebaseKeyName;
    }

    // -------- GETTERS --------

    public String getTitle() {
        return title;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public int getIconResourceId() {
        return iconResourceId;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public String getFirebaseKeyName() {
        return firebaseKeyName;
    }

    // -------- SETTERS --------

    public void setTitle(String title) {
        this.title = title;
    }

    public void setSubtitle(String subtitle) {
        this.subtitle = subtitle;
    }

    public void setIconResourceId(int iconResourceId) {
        this.iconResourceId = iconResourceId;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public void setFirebaseKeyName(String firebaseKeyName) {
        this.firebaseKeyName = firebaseKeyName;
    }
}