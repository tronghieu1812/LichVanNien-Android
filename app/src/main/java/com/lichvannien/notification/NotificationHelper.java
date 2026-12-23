
package com.lichvannien.notification;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.lichvannien.MainActivity;
import com.lichvannien.settings.SettingsManager;

public final class NotificationHelper {

    public static final String CHANNEL_ID =
            "lich_van_nien_reminders";

    public static final int FULL_MOON_NOTIFICATION_ID = 1001;
    public static final int FIRST_DAY_NOTIFICATION_ID = 1002;

    private NotificationHelper() {
    }

    // Tao kenh thong bao
    public static void createNotificationChannel(
            Context context) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            NotificationChannel channel =
                    new NotificationChannel(
                            CHANNEL_ID,
                            "Nhắc nhở lịch vạn niên",
                            NotificationManager.IMPORTANCE_DEFAULT
                    );

            channel.setDescription(
                    "Thông báo ngày rằm, mùng 1 và sự kiện"
            );

            channel.enableVibration(true);

            NotificationManager manager =
                    context.getSystemService(
                            NotificationManager.class
                    );

            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    // Kiem tra quyen thong bao
    public static boolean hasNotificationPermission(
            Context context) {

        if (Build.VERSION.SDK_INT >= 33) {

            if (ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED) {

                return false;
            }
        }

        return NotificationManagerCompat
                .from(context)
                .areNotificationsEnabled();
    }

    // Hien thi thong bao dung chung
    public static boolean showNotification(
            Context context,
            int notificationId,
            String title,
            String message) {

        SettingsManager settingsManager =
                new SettingsManager(context);

        // Kiem tra cai dat thong bao trong ung dung
        if (!settingsManager.isNotificationEnabled()) {
            return false;
        }

        // Kiem tra quyen thong bao cua Android
        if (!hasNotificationPermission(context)) {
            return false;
        }

        createNotificationChannel(context);

        // Mo ung dung khi bam vao thong bao
        Intent intent = new Intent(
                context,
                MainActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TOP
        );

        PendingIntent pendingIntent =
                PendingIntent.getActivity(
                        context,
                        notificationId,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT
                                | PendingIntent.FLAG_IMMUTABLE
                );

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(
                        context,
                        CHANNEL_ID
                )
                        .setSmallIcon(
                                android.R.drawable.ic_dialog_info
                        )
                        .setContentTitle(title)
                        .setContentText(message)
                        .setStyle(
                                new NotificationCompat.BigTextStyle()
                                        .bigText(message)
                        )
                        .setPriority(
                                NotificationCompat.PRIORITY_DEFAULT
                        )
                        .setContentIntent(pendingIntent)
                        .setAutoCancel(true);

        try {

            NotificationManagerCompat
                    .from(context)
                    .notify(notificationId, builder.build());

            return true;

        } catch (SecurityException e) {

            return false;
        }
    }

    // Thong bao ngay ram
    public static boolean showFullMoonNotification(
            Context context) {

        return showNotification(
                context,
                FULL_MOON_NOTIFICATION_ID,
                "Nhắc ngày rằm",
                "Hôm nay là ngày 15 âm lịch."
        );
    }

    // Thong bao ngay mung 1
    public static boolean showFirstDayNotification(
            Context context) {

        return showNotification(
                context,
                FIRST_DAY_NOTIFICATION_ID,
                "Nhắc ngày mùng 1",
                "Hôm nay là ngày mùng 1 âm lịch."
        );
    }

    // Huy thong bao dang hien thi
    public static void cancelNotification(
            Context context,
            int notificationId) {

        NotificationManagerCompat
                .from(context)
                .cancel(notificationId);
    }
}
