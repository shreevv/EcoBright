package com.example.ecobright.models;

/*
 * Model representing a single analytics metric row.
 * Used by AnalyticsAdapter to display values like:
 * - Session duration
 * - Focus time
 * - Trends
 *
 * Can be populated from Firebase or computed locally.
 */
public class AnalyticsItem {

    private String title;
    private long value;

    private int iconResourceId;
    private boolean positiveTrend;

    /*
     * Required empty constructor (useful for flexibility / Firebase mapping if needed)
     */
    public AnalyticsItem() {
    }

    /*
     * Basic constructor
     */
    public AnalyticsItem(String title, long value) {
        this.title = title;
        this.value = value;
    }

    /*
     * Full constructor
     */
    public AnalyticsItem(String title,
                         long value,
                         int iconResourceId,
                         boolean positiveTrend) {

        this.title = title;
        this.value = value;
        this.iconResourceId = iconResourceId;
        this.positiveTrend = positiveTrend;
    }

    // -------- GETTERS --------

    public String getTitle() {
        return title;
    }

    public long getValue() {
        return value;
    }

    public int getIconResourceId() {
        return iconResourceId;
    }

    public boolean isPositiveTrend() {
        return positiveTrend;
    }

    // -------- SETTERS --------

    public void setTitle(String title) {
        this.title = title;
    }

    public void setValue(long value) {
        this.value = value;
    }

    public void setIconResourceId(int iconResourceId) {
        this.iconResourceId = iconResourceId;
    }

    public void setPositiveTrend(boolean positiveTrend) {
        this.positiveTrend = positiveTrend;
    }
}