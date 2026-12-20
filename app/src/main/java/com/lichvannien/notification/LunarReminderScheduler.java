
package com.lichvannien.notification;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import com.lichvannien.settings.SettingsManager;
import com.lichvannien.utilities.LunarReminderUtils;

import java.util.Calendar;
import java.util.TimeZone;

public final class LunarReminderScheduler {

    private static final String TAG =
            "LunarReminderScheduler";

    private static final TimeZone TIME_ZONE =
            TimeZone.getTimeZone("Asia/Ho_Chi_Minh");

    private static final int REQUEST_FULL_MOON = 2001;
    private static final int REQUEST_FIRST_DAY = 2002;

    private LunarReminderScheduler() {
    }

    // Dat lai tat ca lich nhac
    public static void scheduleAll(Context context) {

        scheduleFullMoon(context);
        scheduleFirstDay(context);
    }

    // Dat lich nhac ngay ram
    public static void scheduleFullMoon(Context context) {

        SettingsManager settingsManager =
                new SettingsManager(context);

        cancelFullMoon(context);

        if (!settingsManager.isNotificationEnabled()
                || !settingsManager.isFullMoonEnabled()) {

            return;
        }

        scheduleReminder(
                context,
                15,
                REQUEST_FULL_MOON,
                ReminderReceiver.ACTION_FULL_MOON
        );
    }

    // Dat lich nhac ngay mung 1
    public static void scheduleFirstDay(Context context) {

        SettingsManager settingsManager =
                new SettingsManager(context);

        cancelFirstDay(context);

        if (!settingsManager.isNotificationEnabled()
                || !settingsManager.isFirstDayEnabled()) {

            return;
        }

        scheduleReminder(
                context,
                1,
                REQUEST_FIRST_DAY,
                ReminderReceiver.ACTION_FIRST_DAY
        );
    }

    // Dat lich thong bao dung chung
    private static void scheduleReminder(
            Context context,
            int targetLunarDay,
            int requestCode,
            String action) {

        try {

            SettingsManager settingsManager =
                    new SettingsManager(context);

            Calendar now =
                    Calendar.getInstance(TIME_ZONE);

            Calendar reminderDate =
                    LunarReminderUtils.findNextLunarDay(
                            now,
                            targetLunarDay
                    );

            // Ap dung gio nhac da luu
            applyReminderTime(
                    reminderDate,
                    settingsManager
            );

            // Neu da qua gio nhac thi tim lan tiep theo
            if (!reminderDate.after(now)) {

                Calendar nextDate =
                        (Calendar) reminderDate.clone();

                nextDate.add(
                        Calendar.DAY_OF_MONTH,
                        1
                );

                reminderDate =
                        LunarReminderUtils.findNextLunarDay(
                                nextDate,
                                targetLunarDay
                        );

                applyReminderTime(
                        reminderDate,
                        settingsManager
                );
            }

            AlarmManager alarmManager =
                    (AlarmManager) context.getSystemService(
                            Context.ALARM_SERVICE
                    );

            if (alarmManager == null) {
                return;
            }

            PendingIntent pendingIntent =
                    createPendingIntent(
                            context,
                            requestCode,
                            action,
                            PendingIntent.FLAG_UPDATE_CURRENT
                    );

            long triggerTime =
                    reminderDate.getTimeInMillis();

            // Dat lich nhac, ho tro che do tiet kiem pin
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {

                alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerTime,
                        pendingIntent
                );

            } else {

                alarmManager.set(
                        AlarmManager.RTC_WAKEUP,
                        triggerTime,
                        pendingIntent
                );
            }

            Log.d(
                    TAG,
                    "Da dat lich: "
                            + action
                            + " - "
                            + reminderDate.getTime()
            );

        } catch (IllegalArgumentException |
                 IllegalStateException e) {

            Log.e(TAG, "Loi dat lich nhac", e);
        }
    }

    // Gan gio nhac vao ngay da tim duoc
    private static void applyReminderTime(
            Calendar date,
            SettingsManager settingsManager) {

        date.set(
                Calendar.HOUR_OF_DAY,
                settingsManager.getReminderHour()
        );

        date.set(
                Calendar.MINUTE,
                settingsManager.getReminderMinute()
        );

        date.set(Calendar.SECOND, 0);
        date.set(Calendar.MILLISECOND, 0);
    }

    // Tao PendingIntent rieng cho tung loai nhac
    private static PendingIntent createPendingIntent(
            Context context,
            int requestCode,
            String action,
            int flags) {

        Intent intent = new Intent(
                context,
                ReminderReceiver.class
        );

        intent.setAction(action);

        return PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                flags | PendingIntent.FLAG_IMMUTABLE
        );
    }

    // Huy lich nhac ngay ram
    public static void cancelFullMoon(Context context) {

        cancelReminder(
                context,
                REQUEST_FULL_MOON,
                ReminderReceiver.ACTION_FULL_MOON
        );
    }

    // Huy lich nhac ngay mung 1
    public static void cancelFirstDay(Context context) {

        cancelReminder(
                context,
                REQUEST_FIRST_DAY,
                ReminderReceiver.ACTION_FIRST_DAY
        );
    }

    // Huy tat ca lich nhac am lich
    public static void cancelAll(Context context) {

        cancelFullMoon(context);
        cancelFirstDay(context);
    }

    // Huy lich nhac dung chung
    private static void cancelReminder(
            Context context,
            int requestCode,
            String action) {

        AlarmManager alarmManager =
                (AlarmManager) context.getSystemService(
                        Context.ALARM_SERVICE
                );

        PendingIntent pendingIntent =
                createPendingIntent(
                        context,
                        requestCode,
                        action,
                        PendingIntent.FLAG_NO_CREATE
                );

        if (pendingIntent != null) {

            if (alarmManager != null) {
                alarmManager.cancel(pendingIntent);
            }

            pendingIntent.cancel();
        }
    }
}
