package com.example.ecobright.models;

/*
 * This model represents each ambient sound in Sound Library.
 * Used by SoundAdapter and MediaPlayer logic.
 */
public class SoundItem {

    private String soundKey;
    private String soundName;
    private int soundResourceId;
    private int iconResourceId;
    private int categoryLabelResourceId;

    /*
     * Empty constructor
     */
    public SoundItem() {
    }

    /*
     * Parameterized constructor
     */
    public SoundItem(String soundKey, String soundName, int soundResourceId) {
        this.soundKey = soundKey;
        this.soundName = soundName;
        this.soundResourceId = soundResourceId;
    }

    /*
     * Optional constructor with icon
     */
    public SoundItem(String soundKey,
                     String soundName,
                     int soundResourceId,
                     int iconResourceId,
                     int categoryLabelResourceId) {
        this.soundKey = soundKey;
        this.soundName = soundName;
        this.soundResourceId = soundResourceId;
        this.iconResourceId = iconResourceId;
        this.categoryLabelResourceId = categoryLabelResourceId;
    }

    // -------- GETTERS --------

    public String getSoundKey() {
        return soundKey;
    }

    public String getSoundName() {
        return soundName;
    }

    public int getSoundResourceId() {
        return soundResourceId;
    }

    public int getIconResourceId() {
        return iconResourceId;
    }

    public int getCategoryLabelResourceId() {
        return categoryLabelResourceId;
    }

    // -------- SETTERS --------

    public void setSoundKey(String soundKey) {
        this.soundKey = soundKey;
    }

    public void setSoundName(String soundName) {
        this.soundName = soundName;
    }

    public void setSoundResourceId(int soundResourceId) {
        this.soundResourceId = soundResourceId;
    }

    public void setIconResourceId(int iconResourceId) {
        this.iconResourceId = iconResourceId;
    }

    public void setCategoryLabelResourceId(int categoryLabelResourceId) {
        this.categoryLabelResourceId = categoryLabelResourceId;
    }
}
