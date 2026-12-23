
package com.lichvannien.events;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.util.Log;

import com.lichvannien.settings.SettingsManager;

import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public final class EventReminderScheduler {

    private static final String TAG =
            "EventReminderScheduler";

    private static final String ACTION_EVENT_REMINDER =
            "com.lichvannien.ACTION_EVENT_REMINDER";

    private EventReminderScheduler() {
    }

    // Dat lich nhac cho mot su kien
    public static void schedule(Context context,
                                EventModel event) {

        if (event == null || event.getId() <= 0) {
            return;
        }

        // Huy lich cu truoc khi dat lich moi
        cancel(context, event.getId());

        SettingsManager settingsManager =
                new SettingsManager(context);

        if (!settingsManager.isNotificationEnabled()) {
            Log.d(TAG, "Thong bao chung dang tat");
            return;
        }

        if (!event.isReminder()) {
            return;
        }

        long triggerTime =
                parseReminderTime(event.getReminderTime());

        // Khong dat lich trong qua khu
        if (triggerTime <= System.currentTimeMillis()) {

            Log.d(TAG,
                    "Bo qua lich da qua: " + event.getId());

            return;
        }

        AlarmManager alarmManager =
                (AlarmManager) context.getSystemService(
                        Context.ALARM_SERVICE
                );

        if (alarmManager == null) {
            return;
        }

        Intent intent = createIntent(
                context,
                event.getId()
        );

        intent.putExtra("event_title", event.getTitle());
        intent.putExtra("event_desc", event.getDescription());
        intent.putExtra("event_id", event.getId());

        PendingIntent pendingIntent =
                PendingIntent.getBroadcast(
                        context,
                        0,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT
                                | PendingIntent.FLAG_IMMUTABLE
                );

        // Dat lich nhac chinh xac
        scheduleAlarm(
                alarmManager,
                triggerTime,
                pendingIntent
        );

        Log.d(TAG,
                "Da dat lich su kien ID: "
                        + event.getId()
                        + " - "
                        + event.getReminderTime());
    }

    // Dat Exact Alarm neu co quyen
    private static void scheduleAlarm(
            AlarmManager alarmManager,
            long triggerTime,
            PendingIntent pendingIntent) {

        try {

            // Android 12 tro len
            if (Build.VERSION.SDK_INT
                    >= Build.VERSION_CODES.S) {

                if (alarmManager.canScheduleExactAlarms()) {

                    alarmManager.setExactAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            triggerTime,
                            pendingIntent
                    );

                    Log.d(TAG, "Da dat Exact Alarm");

                } else {

                    // Chua co quyen thi dung Inexact Alarm
                    scheduleInexactAlarm(
                            alarmManager,
                            triggerTime,
                            pendingIntent
                    );

                    Log.w(TAG,
                            "Chua co quyen Exact Alarm");
                }

                // Android 6 den Android 11
            } else if (Build.VERSION.SDK_INT
                    >= Build.VERSION_CODES.M) {

                alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerTime,
                        pendingIntent
                );

                Log.d(TAG, "Da dat Exact Alarm");

            } else {

                alarmManager.setExact(
                        AlarmManager.RTC_WAKEUP,
                        triggerTime,
                        pendingIntent
                );

                Log.d(TAG, "Da dat Exact Alarm");
            }

        } catch (SecurityException e) {

            Log.w(TAG,
                    "Khong the dat Exact Alarm", e);

            // Tranh crash neu khong co quyen
            scheduleInexactAlarm(
                    alarmManager,
                    triggerTime,
                    pendingIntent
            );
        }
    }

    // Phuong an du phong khi khong co quyen Exact Alarm
    private static void scheduleInexactAlarm(
            AlarmManager alarmManager,
            long triggerTime,
            PendingIntent pendingIntent) {

        if (Build.VERSION.SDK_INT
                >= Build.VERSION_CODES.M) {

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

        Log.d(TAG, "Da dat Inexact Alarm");
    }

    // Huy lich nhac cua mot su kien
    public static void cancel(Context context,
                              long eventId) {

        if (eventId <= 0) {
            return;
        }

        Intent intent = createIntent(context, eventId);

        PendingIntent pendingIntent =
                PendingIntent.getBroadcast(
                        context,
                        0,
                        intent,
                        PendingIntent.FLAG_NO_CREATE
                                | PendingIntent.FLAG_IMMUTABLE
                );

        if (pendingIntent == null) {
            return;
        }

        AlarmManager alarmManager =
                (AlarmManager) context.getSystemService(
                        Context.ALARM_SERVICE
                );

        if (alarmManager != null) {
            alarmManager.cancel(pendingIntent);
        }

        pendingIntent.cancel();

        Log.d(TAG,
                "Da huy lich su kien ID: " + eventId);
    }

    // Khoi phuc cac lich nhac con hieu luc
    public static void scheduleAll(Context context) {

        SettingsManager settingsManager =
                new SettingsManager(context);

        if (!settingsManager.isNotificationEnabled()) {

            cancelAll(context);

            return;
        }

        DatabaseHelper dbHelper =
                new DatabaseHelper(context);

        try {

            List<EventModel> events =
                    dbHelper.getAllEvents();

            for (EventModel event : events) {
                schedule(context, event);
            }

        } finally {

            dbHelper.close();
        }

        Log.d(TAG, "Da cap nhat tat ca lich su kien");
    }

    // Huy tat ca lich nhac su kien
    public static void cancelAll(Context context) {

        DatabaseHelper dbHelper =
                new DatabaseHelper(context);

        try {

            List<EventModel> events =
                    dbHelper.getAllEvents();

            for (EventModel event : events) {
                cancel(context, event.getId());
            }

        } finally {

            dbHelper.close();
        }

        Log.d(TAG, "Da huy tat ca lich su kien");
    }

    // Tao Intent rieng cho tung su kien
    private static Intent createIntent(
            Context context,
            long eventId) {

        Intent intent =
                new Intent(context, AlarmReceiver.class);

        intent.setAction(ACTION_EVENT_REMINDER);

        intent.setData(
                Uri.parse(
                        "lichvannien://event-reminder/"
                                + eventId
                )
        );

        return intent;
    }

    // Chuyen thoi gian nhac sang milliseconds
    private static long parseReminderTime(String value) {

        if (value == null || value.trim().isEmpty()) {
            return -1;
        }

        String reminderTime = value.trim();

        SimpleDateFormat format =
                new SimpleDateFormat(
                        "yyyy-MM-dd HH:mm",
                        Locale.US
                );

        format.setLenient(false);

        format.setTimeZone(
                TimeZone.getTimeZone("Asia/Ho_Chi_Minh")
        );

        ParsePosition position = new ParsePosition(0);

        Date date = format.parse(
                reminderTime,
                position
        );

        if (date == null
                || position.getIndex()
                != reminderTime.length()) {

            Log.w(TAG,
                    "Thoi gian khong hop le: " + value);

            return -1;
        }

        return date.getTime();
    }
}
