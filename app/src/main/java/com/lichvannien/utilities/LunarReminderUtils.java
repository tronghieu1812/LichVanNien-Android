
package com.lichvannien.utilities;

import com.lichvannien.calendar.utils.LunarCalendarUtils;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

public final class LunarReminderUtils {

    private static final TimeZone TIME_ZONE =
            TimeZone.getTimeZone("Asia/Ho_Chi_Minh");

    private LunarReminderUtils() {
    }

    // Tim ngay ram tiep theo
    public static Calendar getNextFullMoon() {

        return findNextLunarDay(
                Calendar.getInstance(TIME_ZONE), 15
        );
    }

    // Tim ngay mung 1 tiep theo
    public static Calendar getNextFirstDay() {

        return findNextLunarDay(
                Calendar.getInstance(TIME_ZONE), 1
        );
    }

    // Tim ngay am lich tu ngay bat dau
    public static Calendar findNextLunarDay(
            Calendar startDate, int targetLunarDay) {

        if (targetLunarDay != 1
                && targetLunarDay != 15) {

            throw new IllegalArgumentException(
                    "Chi ho tro ngay mung 1 va ngay ram"
            );
        }

        Calendar date =
                new GregorianCalendar(TIME_ZONE);

        date.setTimeInMillis(
                startDate.getTimeInMillis()
        );

        // Chuan hoa ve dau ngay
        date.set(Calendar.HOUR_OF_DAY, 0);
        date.set(Calendar.MINUTE, 0);
        date.set(Calendar.SECOND, 0);
        date.set(Calendar.MILLISECOND, 0);

        // Tim trong toi da 35 ngay
        for (int i = 0; i < 35; i++) {

            int day = date.get(
                    Calendar.DAY_OF_MONTH
            );

            int month = date.get(
                    Calendar.MONTH
            ) + 1;

            int year = date.get(
                    Calendar.YEAR
            );

            int[] lunar = LunarCalendarUtils
                    .convertSolarToLunar(
                            day, month, year
                    );

            // Neu dung ngay am lich can tim
            if (lunar[0] == targetLunarDay) {

                return (Calendar) date.clone();
            }

            // Chuyen sang ngay tiep theo
            date.add(Calendar.DAY_OF_MONTH, 1);
        }

        throw new IllegalStateException(
                "Khong tim thay ngay am lich phu hop"
        );
    }
}
