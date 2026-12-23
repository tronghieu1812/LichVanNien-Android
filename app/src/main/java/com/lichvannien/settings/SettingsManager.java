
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

    // Luu ngay gui thong bao gan nhat
    private static final String KEY_LAST_FULL_MOON_DATE =
            "last_full_moon_date";

    private static final String KEY_LAST_FIRST_DAY_DATE =
            "last_first_day_date";

    private final SharedPreferences preferences;

    public SettingsManager(Context context) {

        preferences = context.getSharedPreferences(
                PREF_NAME,
                Context.MODE_PRIVATE
        );
    }

    // CN22 - Che do sang/toi
    public void setDarkMode(boolean enabled) {

        preferences.edit()
                .putBoolean(KEY_DARK_MODE, enabled)
                .apply();
    }

    public boolean isDarkMode() {

        return preferences.getBoolean(
                KEY_DARK_MODE,
                false
        );
    }

    // CN23 - Bat/tat thong bao
    public void setNotificationEnabled(boolean enabled) {

        preferences.edit()
                .putBoolean(KEY_NOTIFICATION, enabled)
                .apply();
    }

    public boolean isNotificationEnabled() {

        return preferences.getBoolean(
                KEY_NOTIFICATION,
                true
        );
    }

    // CN18 - Nhac ngay ram
    public void setFullMoonEnabled(boolean enabled) {

        preferences.edit()
                .putBoolean(KEY_FULL_MOON, enabled)
                .apply();
    }

    public boolean isFullMoonEnabled() {

        return preferences.getBoolean(
                KEY_FULL_MOON,
                false
        );
    }

    // CN19 - Nhac ngay mung 1
    public void setFirstDayEnabled(boolean enabled) {

        preferences.edit()
                .putBoolean(KEY_FIRST_DAY, enabled)
                .apply();
    }

    public boolean isFirstDayEnabled() {

        return preferences.getBoolean(
                KEY_FIRST_DAY,
                false
        );
    }

    // CN24 - Cai dat gio nhac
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

    // ========================================
    // CHONG GUI THONG BAO TRUNG
    // ========================================

    // Luu ngay gui thong bao ngay ram gan nhat
    public void setLastFullMoonDate(String date) {

        preferences.edit()
                .putString(KEY_LAST_FULL_MOON_DATE, date)
                .apply();
    }

    // Lay ngay gui thong bao ngay ram gan nhat
    public String getLastFullMoonDate() {

        return preferences.getString(
                KEY_LAST_FULL_MOON_DATE,
                ""
        );
    }

    // Luu ngay gui thong bao mung 1 gan nhat
    public void setLastFirstDayDate(String date) {

        preferences.edit()
                .putString(KEY_LAST_FIRST_DAY_DATE, date)
                .apply();
    }

    // Lay ngay gui thong bao mung 1 gan nhat
    public String getLastFirstDayDate() {

        return preferences.getString(
                KEY_LAST_FIRST_DAY_DATE,
                ""
        );
    }

    // Kiem tra da gui thong bao ngay ram hay chua
    public boolean hasFullMoonNotificationSent(String date) {

        return date != null &&
                date.equals(getLastFullMoonDate());
    }

    // Kiem tra da gui thong bao mung 1 hay chua
    public boolean hasFirstDayNotificationSent(String date) {

        return date != null &&
                date.equals(getLastFirstDayDate());
    }
}
