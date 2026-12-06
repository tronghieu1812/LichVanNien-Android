
package com.lichvannien.settings;

import android.content.Context;
import android.content.SharedPreferences;

public class SettingsManager {

    private static final String PREF_NAME = "app_settings";

    private static final String KEY_DARK_MODE = "dark_mode";
    private static final String KEY_NOTIFICATION = "notification_enabled";
    private static final String KEY_FULL_MOON = "full_moon_enabled";
    private static final String KEY_FIRST_DAY = "first_day_enabled";
    private static final String KEY_HOUR = "reminder_hour";
    private static final String KEY_MINUTE = "reminder_minute";

    private final SharedPreferences preferences;

    public SettingsManager(Context context) {
        preferences = context.getSharedPreferences(
                PREF_NAME,
                Context.MODE_PRIVATE
        );
    }

    // CN22 - Chế độ sáng/tối
    public void setDarkMode(boolean enabled) {
        preferences.edit()
                .putBoolean(KEY_DARK_MODE, enabled)
                .apply();
    }

    public boolean isDarkMode() {
        return preferences.getBoolean(KEY_DARK_MODE, false);
    }

    // CN23 - Bật/tắt thông báo
    public void setNotificationEnabled(boolean enabled) {
        preferences.edit()
                .putBoolean(KEY_NOTIFICATION, enabled)
                .apply();
    }

    public boolean isNotificationEnabled() {
        return preferences.getBoolean(KEY_NOTIFICATION, true);
    }

    // CN18 - Nhắc ngày rằm
    public void setFullMoonEnabled(boolean enabled) {
        preferences.edit()
                .putBoolean(KEY_FULL_MOON, enabled)
                .apply();
    }

    public boolean isFullMoonEnabled() {
        return preferences.getBoolean(KEY_FULL_MOON, false);
    }

    // CN19 - Nhắc ngày mùng 1
    public void setFirstDayEnabled(boolean enabled) {
        preferences.edit()
                .putBoolean(KEY_FIRST_DAY, enabled)
                .apply();
    }

    public boolean isFirstDayEnabled() {
        return preferences.getBoolean(KEY_FIRST_DAY, false);
    }

    // CN24 - Cài đặt giờ nhắc
    public void setReminderTime(int hour, int minute) {
        if (hour < 0 || hour > 23 ||
                minute < 0 || minute > 59) {
            throw new IllegalArgumentException(
                    "Thời gian không hợp lệ"
            );
        }

        preferences.edit()
                .putInt(KEY_HOUR, hour)
                .putInt(KEY_MINUTE, minute)
                .apply();
    }

    public int getReminderHour() {
        return preferences.getInt(KEY_HOUR, 7);
    }

    public int getReminderMinute() {
        return preferences.getInt(KEY_MINUTE, 0);
    }
}
