
package com.lichvannien.calendar.utils;

import java.util.Calendar;
import java.util.TimeZone;

public final class SolarCalendarUtils {

    private SolarCalendarUtils() {
    }

    // Kiểm tra năm nhuận dương lịch
    public static boolean isLeapYear(int year) {
        return year % 400 == 0
                || (year % 4 == 0 && year % 100 != 0);
    }

    // Số ngày trong tháng
    public static int getDaysInMonth(int month, int year) {
        switch (month) {
            case 2:
                return isLeapYear(year) ? 29 : 28;

            case 4:
            case 6:
            case 9:
            case 11:
                return 30;

            case 1:
            case 3:
            case 5:
            case 7:
            case 8:
            case 10:
            case 12:
                return 31;

            default:
                throw new IllegalArgumentException(
                        "Tháng không hợp lệ");
        }
    }

    // Kiểm tra ngày hợp lệ
    public static boolean isValidDate(
            int day, int month, int year) {

        if (year < 1 || month < 1 || month > 12) {
            return false;
        }

        return day >= 1
                && day <= getDaysInMonth(month, year);
    }

    // Chuyển ngày dương lịch sang số ngày Julius
    public static int toJulianDay(
            int day, int month, int year) {

        if (!isValidDate(day, month, year)) {
            throw new IllegalArgumentException(
                    "Ngày không hợp lệ");
        }

        int a = (14 - month) / 12;
        int y = year + 4800 - a;
        int m = month + 12 * a - 3;

        return day
                + (153 * m + 2) / 5
                + 365 * y
                + y / 4
                - y / 100
                + y / 400
                - 32045;
    }

    // Lấy ngày hiện tại theo múi giờ Việt Nam
    public static int[] getToday() {
        Calendar calendar = Calendar.getInstance(
                TimeZone.getTimeZone("Asia/Ho_Chi_Minh"));

        return new int[]{
                calendar.get(Calendar.DAY_OF_MONTH),
                calendar.get(Calendar.MONTH) + 1,
                calendar.get(Calendar.YEAR)
        };
    }

    // Lấy tên thứ trong tuần
    public static String getDayOfWeek(
            int day, int month, int year) {

        String[] weekdays = {
                "Thứ hai",
                "Thứ ba",
                "Thứ tư",
                "Thứ năm",
                "Thứ sáu",
                "Thứ bảy",
                "Chủ nhật"
        };

        int julianDay = toJulianDay(day, month, year);

        return weekdays[julianDay % 7];
    }
}

