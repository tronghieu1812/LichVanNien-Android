
package com.lichvannien.notification;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.lichvannien.calendar.utils.LunarCalendarUtils;
import com.lichvannien.events.EventReminderScheduler;
import com.lichvannien.settings.SettingsManager;

import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

public class ReminderReceiver extends BroadcastReceiver {

    private static final String TAG = "ReminderReceiver";

    private static final TimeZone TIME_ZONE =
            TimeZone.getTimeZone("Asia/Ho_Chi_Minh");

    public static final String ACTION_FULL_MOON =
            "com.lichvannien.ACTION_FULL_MOON";

    public static final String ACTION_FIRST_DAY =
            "com.lichvannien.ACTION_FIRST_DAY";

    @Override
    public void onReceive(Context context, Intent intent) {

        if (intent == null || intent.getAction() == null) {
            return;
        }

        String action = intent.getAction();

        SettingsManager settingsManager =
                new SettingsManager(context);

        // ========================================
        // KHOI PHUC LICH SAU KHI KHOI DONG LAI
        // ========================================

        if (Intent.ACTION_BOOT_COMPLETED.equals(action)) {

            // Khoi phuc lich nhac am lich
            LunarReminderScheduler.scheduleAll(context);

            // Khoi phuc lich nhac su kien
            EventReminderScheduler.scheduleAll(context);

            Log.d(TAG, "Da khoi phuc tat ca lich nhac");

            return;
        }

        // ========================================
        // THAY DOI NGAY GIO HOAC MUI GIO
        // ========================================

        if (Intent.ACTION_TIME_CHANGED.equals(action)
                || Intent.ACTION_TIMEZONE_CHANGED.equals(action)) {

            // Cap nhat lich nhac am lich
            LunarReminderScheduler.scheduleAll(context);

            // Cap nhat lich nhac su kien
            EventReminderScheduler.scheduleAll(context);

            Log.d(TAG, "Da cap nhat tat ca lich nhac");

            return;
        }

        // Kiem tra cai dat thong bao chung
        if (!settingsManager.isNotificationEnabled()) {

            LunarReminderScheduler.cancelAll(context);

            EventReminderScheduler.cancelAll(context);

            Log.d(TAG, "Thong bao chung dang tat");

            return;
        }

        // Lay ngay hien tai theo mui gio Viet Nam
        Calendar today = Calendar.getInstance(TIME_ZONE);

        String todayDate = getDateKey(today);

        // ========================================
        // XU LY NHAC NGAY RAM
        // ========================================

        if (ACTION_FULL_MOON.equals(action)) {

            if (!settingsManager.isFullMoonEnabled()) {

                LunarReminderScheduler.cancelFullMoon(context);

                return;
            }

            if (isLunarDay(today, 15)) {

                // Kiem tra thong bao trung
                if (!settingsManager
                        .hasFullMoonNotificationSent(todayDate)) {

                    boolean sent = NotificationHelper
                            .showFullMoonNotification(context);

                    // Chi luu khi gui thong bao thanh cong
                    if (sent) {

                        settingsManager.setLastFullMoonDate(
                                todayDate
                        );

                        Log.d(
                                TAG,
                                "Da gui thong bao ngay ram: "
                                        + todayDate
                        );

                    } else {

                        Log.w(
                                TAG,
                                "Khong gui duoc thong bao ngay ram"
                        );
                    }

                } else {

                    Log.d(
                            TAG,
                            "Bo qua thong bao ngay ram bi trung: "
                                    + todayDate
                    );
                }

            } else {

                Log.d(TAG, "Hom nay khong phai ngay ram");
            }

            // Tu dong dat lich nhac lan tiep theo
            LunarReminderScheduler.scheduleFullMoon(context);

            // ========================================
            // XU LY NHAC NGAY MUNG 1
            // ========================================

        } else if (ACTION_FIRST_DAY.equals(action)) {

            if (!settingsManager.isFirstDayEnabled()) {

                LunarReminderScheduler.cancelFirstDay(context);

                return;
            }

            if (isLunarDay(today, 1)) {

                // Kiem tra thong bao trung
                if (!settingsManager
                        .hasFirstDayNotificationSent(todayDate)) {

                    boolean sent = NotificationHelper
                            .showFirstDayNotification(context);

                    // Chi luu khi gui thong bao thanh cong
                    if (sent) {

                        settingsManager.setLastFirstDayDate(
                                todayDate
                        );

                        Log.d(
                                TAG,
                                "Da gui thong bao mung 1: "
                                        + todayDate
                        );

                    } else {

                        Log.w(
                                TAG,
                                "Khong gui duoc thong bao mung 1"
                        );
                    }

                } else {

                    Log.d(
                            TAG,
                            "Bo qua thong bao mung 1 bi trung: "
                                    + todayDate
                    );
                }

            } else {

                Log.d(TAG, "Hom nay khong phai mung 1");
            }

            // Tu dong dat lich nhac lan tiep theo
            LunarReminderScheduler.scheduleFirstDay(context);
        }
    }

    // Tao khoa ngay theo dinh dang yyyy-MM-dd
    private String getDateKey(Calendar date) {

        return String.format(
                Locale.US,
                "%04d-%02d-%02d",
                date.get(Calendar.YEAR),
                date.get(Calendar.MONTH) + 1,
                date.get(Calendar.DAY_OF_MONTH)
        );
    }

    // Kiem tra ngay am lich
    private boolean isLunarDay(
            Calendar date,
            int targetDay) {

        try {

            int day = date.get(Calendar.DAY_OF_MONTH);

            int month = date.get(Calendar.MONTH) + 1;

            int year = date.get(Calendar.YEAR);

            int[] lunarDate =
                    LunarCalendarUtils.convertSolarToLunar(
                            day,
                            month,
                            year
                    );

            return lunarDate[0] == targetDay;

        } catch (IllegalArgumentException e) {

            Log.e(TAG, "Loi chuyen doi am lich", e);

            return false;
        }
    }
}
