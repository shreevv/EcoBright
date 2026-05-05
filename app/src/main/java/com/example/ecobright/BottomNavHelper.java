package com.example.ecobright;

import android.app.Activity;
import android.content.Intent;
import android.view.View;
import android.widget.TextView;

public final class BottomNavHelper {

    private BottomNavHelper() {
    }

    public static void setupBottomNav(Activity activity, int selectedViewId) {
        bindNavigation(activity, R.id.nav_home_item, MainActivity.class);
        bindNavigation(activity, R.id.nav_tasks_item, TaskManagerActivity.class);
        bindNavigation(activity, R.id.nav_focus_item, FocusSessionActivity.class);
        bindNavigation(activity, R.id.nav_analytics_item, AnalyticsActivity.class);
        bindNavigation(activity, R.id.nav_leaderboard_item, LeaderboardActivity.class);
        bindNavigation(activity, R.id.nav_map_item, MapActivity.class);
        bindNavigation(activity, R.id.nav_settings_item, SettingsActivity.class);
        updateSelection(activity, selectedViewId);
    }

    private static void bindNavigation(Activity activity, int viewId, Class<?> targetActivityClass) {
        View navView = activity.findViewById(viewId);

        if (navView == null) {
            return;
        }

        navView.setOnClickListener(view -> {
            if (activity.getClass().equals(targetActivityClass)) {
                return;
            }

            Intent navigationIntent = new Intent(activity, targetActivityClass);
            navigationIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            activity.startActivity(navigationIntent);
        });
    }

    private static void updateSelection(Activity activity, int selectedViewId) {
        int[] navItemIds = new int[]{
                R.id.nav_home_item,
                R.id.nav_tasks_item,
                R.id.nav_focus_item,
                R.id.nav_analytics_item,
                R.id.nav_leaderboard_item,
                R.id.nav_map_item,
                R.id.nav_settings_item
        };

        for (int navItemId : navItemIds) {
            View navView = activity.findViewById(navItemId);

            if (navView instanceof TextView) {
                boolean isSelected = navItemId == selectedViewId;
                navView.setAlpha(isSelected ? 1f : 0.65f);
                navView.setSelected(isSelected);
            }
        }
    }
}
