package com.example.ecobright.utils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/*
 * DateHelper handles date and time formatting.
 *
 * It keeps date logic separate from Activities and Adapters.
 *
 * Used in:
 * - Task deadline display
 * - Session summary
 * - Analytics
 * - Environment logs
 */
public class DateHelper {

    /*
     * Private constructor prevents unnecessary object creation.
     * All methods are static helper methods.
     */
    private DateHelper() {
    }

    /*
     * Returns current timestamp for Firebase.
     */
    public static long getCurrentTimestamp() {
        return System.currentTimeMillis();
    }

    /*
     * Converts timestamp to readable date.
     */
    public static String convertTimestampToReadableDate(long timestamp) {

        Date dateObject = new Date(timestamp);

        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(
                "dd MMM yyyy",
                Locale.getDefault()
        );

        return simpleDateFormat.format(dateObject);
    }

    /*
     * Converts timestamp to readable time.
     */
    public static String convertTimestampToReadableTime(long timestamp) {

        Date dateObject = new Date(timestamp);

        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(
                "hh:mm a",
                Locale.getDefault()
        );

        return simpleDateFormat.format(dateObject);
    }

    /*
     * Converts timestamp to readable date and time.
     */
    public static String convertTimestampToReadableDateTime(long timestamp) {

        Date dateObject = new Date(timestamp);

        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(
                "dd MMM yyyy, hh:mm a",
                Locale.getDefault()
        );

        return simpleDateFormat.format(dateObject);
    }

    /*
     * Returns only day name for analytics display.
     */
    public static String convertTimestampToDayName(long timestamp) {

        Date dateObject = new Date(timestamp);

        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(
                "EEEE",
                Locale.getDefault()
        );

        return simpleDateFormat.format(dateObject);
    }

    /*
     * Returns month name for monthly analytics.
     */
    public static String convertTimestampToMonthName(long timestamp) {

        Date dateObject = new Date(timestamp);

        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(
                "MMMM",
                Locale.getDefault()
        );

        return simpleDateFormat.format(dateObject);
    }

    /*
     * Checks whether a timestamp belongs to today.
     */
    public static boolean isTimestampFromToday(long timestamp) {

        String givenDate = convertTimestampToReadableDate(timestamp);
        String todayDate = convertTimestampToReadableDate(System.currentTimeMillis());

        return givenDate.equals(todayDate);
    }

    /*
     * Returns a simple deadline label from timestamp.
     */
    public static String getDeadlineDisplayText(long deadlineTimestamp) {

        if (deadlineTimestamp <= 0) {
            return "";
        }

        return convertTimestampToReadableDate(deadlineTimestamp);
    }
}