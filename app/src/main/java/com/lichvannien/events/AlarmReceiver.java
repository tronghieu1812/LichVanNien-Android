package com.lichvannien.events;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import androidx.core.app.NotificationCompat;

import com.lichvannien.settings.SettingsManager;
import com.lichvannien.notification.NotificationHelper;

public class AlarmReceiver extends BroadcastReceiver {

    private static final String TAG = "EventAlarmReceiver";

    private static final String CHANNEL_ID =
            "event_reminder_channel";

    @Override
    public void onReceive(Context context, Intent intent) {

        Log.d(TAG, "BAT DAU NHAN BROADCAST");

        if (intent == null) {
            Log.e(TAG, "Intent bi null");
            return;
        }

        Log.d(TAG, "Action: " + intent.getAction());
        Log.d(TAG, "Data: " + intent.getData());

        // Dong bo cai dat thong bao chung cua TV3
        SettingsManager settingsManager =
                new SettingsManager(context);

        Log.d(TAG, "Thong bao chung: "
                + settingsManager.isNotificationEnabled());

        if (!settingsManager.isNotificationEnabled()) {
            Log.d(TAG, "Thong bao chung dang tat");
            return;
        }

        // Kiem tra quyen thong bao
        boolean hasPermission =
                NotificationHelper.hasNotificationPermission(context);

        Log.d(TAG, "Quyen thong bao: " + hasPermission);

        if (!hasPermission) {
            Log.w(TAG, "Chua co quyen thong bao");
            return;
        }

        // Lay du lieu su kien
        String title = intent.getStringExtra("event_title");

        String description =
                intent.getStringExtra("event_desc");

        long eventId =
                intent.getLongExtra("event_id", -1);

        Log.d(TAG, "Event ID: " + eventId);

        NotificationManager notificationManager =
                (NotificationManager) context.getSystemService(
                        Context.NOTIFICATION_SERVICE
                );

        if (notificationManager == null) {
            Log.e(TAG, "NotificationManager bi null");
            return;
        }

        // Tao kenh thong bao su kien
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            NotificationChannel channel =
                    new NotificationChannel(
                            CHANNEL_ID,
                            "Nhắc nhở sự kiện",
                            NotificationManager.IMPORTANCE_HIGH
                    );

            channel.setDescription(
                    "Thông báo nhắc nhở sự kiện lịch vạn niên"
            );

            notificationManager.createNotificationChannel(channel);

            Log.d(TAG, "Da tao kenh thong bao: " + CHANNEL_ID);

            // Kiem tra trang thai kenh thong bao
            NotificationChannel currentChannel =
                    notificationManager.getNotificationChannel(
                            CHANNEL_ID
                    );

            if (currentChannel != null) {

                Log.d(TAG, "Channel importance: "
                        + currentChannel.getImportance());

                if (currentChannel.getImportance()
                        == NotificationManager.IMPORTANCE_NONE) {

                    Log.w(TAG, "Kenh thong bao dang bi chan");
                    return;
                }
            }
        }

        // Tao noi dung thong bao
        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(
                        context,
                        CHANNEL_ID
                )
                        .setSmallIcon(
                                android.R.drawable.ic_menu_agenda
                        )
                        .setContentTitle(
                                title != null
                                        ? title
                                        : "Sự kiện sắp diễn ra"
                        )
                        .setContentText(
                                description != null
                                        ? description
                                        : "Bạn có sự kiện quan trọng vào lúc này."
                        )
                        .setPriority(
                                NotificationCompat.PRIORITY_HIGH
                        )
                        .setAutoCancel(true);

        // Gui thong bao
        try {

            Log.d(TAG, "CHUAN BI GUI THONG BAO");

            notificationManager.notify(
                    (int) System.currentTimeMillis(),
                    builder.build()
            );

            Log.d(TAG, "Da yeu cau gui thong bao su kien");

        } catch (SecurityException e) {

            Log.e(TAG, "Khong co quyen gui thong bao", e);
        }
    }
}