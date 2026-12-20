
package com.lichvannien.utilities;

import com.lichvannien.calendar.utils.LunarCalendarUtils;
import com.lichvannien.calendar.utils.SolarCalendarUtils;

import java.util.Calendar;
import java.util.TimeZone;

public final class TetCountdownUtils {

    private TetCountdownUtils() {
    }

    // Lay ngay hien tai theo mui gio Viet Nam
    public static int[] getToday() {

        Calendar calendar = Calendar.getInstance(
                TimeZone.getTimeZone("Asia/Ho_Chi_Minh")
        );

        return new int[]{
                calendar.get(Calendar.DAY_OF_MONTH),
                calendar.get(Calendar.MONTH) + 1,
                calendar.get(Calendar.YEAR)
        };
    }

    // Tim ngay Tet Nguyen dan gan nhat chua qua
    public static int[] getNextTetDate(
            int day, int month, int year) {

        if (!SolarCalendarUtils.isValidDate(day, month, year)
                || year < 1900 || year > 2100) {

            throw new IllegalArgumentException(
                    "Ngay ngoai pham vi ho tro"
            );
        }

        int todayJulian = SolarCalendarUtils.toJulianDay(
                day, month, year
        );

        // Chuyen mung 1 Tet nam hien tai sang duong lich
        int[] tetDate = LunarCalendarUtils.convertLunarToSolar(
                1, 1, year, false
        );

        int tetJulian = SolarCalendarUtils.toJulianDay(
                tetDate[0], tetDate[1], tetDate[2]
        );

        // Neu Tet nam nay da qua
        if (tetJulian < todayJulian) {

            if (year == 2100) {
                throw new IllegalArgumentException(
                        "Tet tiep theo ngoai pham vi ho tro"
                );
            }

            tetDate = LunarCalendarUtils.convertLunarToSolar(
                    1, 1, year + 1, false
            );
        }

        return tetDate;
    }

    // Tim ngay Tet tinh tu hom nay
    public static int[] getNextTetDate() {

        int[] today = getToday();

        return getNextTetDate(
                today[0], today[1], today[2]
        );
    }

    // Tinh so ngay con lai den Tet
    public static int getDaysUntilTet(
            int day, int month, int year) {

        int[] tetDate = getNextTetDate(day, month, year);

        int todayJulian = SolarCalendarUtils.toJulianDay(
                day, month, year
        );

        int tetJulian = SolarCalendarUtils.toJulianDay(
                tetDate[0], tetDate[1], tetDate[2]
        );

        return tetJulian - todayJulian;
    }

    // Tinh so ngay con lai tinh tu hom nay
    public static int getDaysUntilTet() {

        int[] today = getToday();

        return getDaysUntilTet(
                today[0], today[1], today[2]
        );
    }
}
