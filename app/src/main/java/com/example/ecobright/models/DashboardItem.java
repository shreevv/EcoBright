package com.example.ecobright.models;

/*
 * This model represents each item shown on the main dashboard.
 * It is used by DashboardAdapter to bind UI.
 */
public class DashboardItem {

    private String title;
    private String subtitle;
    private int iconResourceId;

    /*
     * Empty constructor required for flexibility
     */
    public DashboardItem() {
    }

    /*
     * Parameterized constructor for easy object creation
     */
    public DashboardItem(String title, String subtitle, int iconResourceId) {
        this.title = title;
        this.subtitle = subtitle;
        this.iconResourceId = iconResourceId;
    }

    // Getter for title
    public String getTitle() {
        return title;
    }

    // Setter for title
    public void setTitle(String title) {
        this.title = title;
    }

    // Getter for subtitle
    public String getSubtitle() {
        return subtitle;
    }

    // Setter for subtitle
    public void setSubtitle(String subtitle) {
        this.subtitle = subtitle;
    }

    // Getter for icon resource
    public int getIconResourceId() {
        return iconResourceId;
    }

    // Setter for icon resource
    public void setIconResourceId(int iconResourceId) {
        this.iconResourceId = iconResourceId;
    }
}