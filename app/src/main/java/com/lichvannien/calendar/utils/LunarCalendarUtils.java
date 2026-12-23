
package com.lichvannien.calendar.utils;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

public final class LunarCalendarUtils {

    private static final double TIME_ZONE = 7.0;
    private static final double PI = Math.PI;
    private static final double SYNODIC_MONTH = 29.530588853;
    private static final double EPOCH = 2415021.076998695;

    private LunarCalendarUtils() {
    }

    private static int floor(double value) {
        return (int) Math.floor(value);
    }

    // Tính thời điểm sóc (trăng mới)
    private static double newMoon(int k) {

        double t = k / 1236.85;
        double t2 = t * t;
        double t3 = t2 * t;
        double dr = PI / 180.0;

        double jd = 2415020.75933
                + 29.53058868 * k
                + 0.0001178 * t2
                - 0.000000155 * t3;

        jd += 0.00033 * Math.sin(
                (166.56 + 132.87 * t
                        - 0.009173 * t2) * dr);

        double m = 359.2242
                + 29.10535608 * k
                - 0.0000333 * t2
                - 0.00000347 * t3;

        double mp = 306.0253
                + 385.81691806 * k
                + 0.0107306 * t2
                + 0.00001236 * t3;

        double f = 21.2964
                + 390.67050646 * k
                - 0.0016528 * t2
                - 0.00000239 * t3;

        double correction =
                (0.1734 - 0.000393 * t)
                        * Math.sin(m * dr)
                        + 0.0021 * Math.sin(2 * m * dr)
                        - 0.4068 * Math.sin(mp * dr)
                        + 0.0161 * Math.sin(2 * mp * dr)
                        - 0.0004 * Math.sin(3 * mp * dr)
                        + 0.0104 * Math.sin(2 * f * dr)
                        - 0.0051 * Math.sin((m + mp) * dr)
                        - 0.0074 * Math.sin((m - mp) * dr)
                        + 0.0004 * Math.sin((2 * f + m) * dr)
                        - 0.0004 * Math.sin((2 * f - m) * dr)
                        - 0.0006 * Math.sin((2 * f + mp) * dr)
                        + 0.0010 * Math.sin((2 * f - mp) * dr)
                        + 0.0005 * Math.sin((2 * mp + m) * dr);

        double deltaT;

        if (t < -11) {
            deltaT = 0.001
                    + 0.000839 * t
                    + 0.0002261 * t2
                    - 0.00000845 * t3
                    - 0.000000081 * t * t3;
        } else {
            deltaT = -0.000278
                    + 0.000265 * t
                    + 0.000262 * t2;
        }

        return jd + correction - deltaT;
    }

    // Ngày bắt đầu tháng âm lịch tại Việt Nam
    private static int newMoonDay(int k) {
        return floor(newMoon(k)
                + 0.5 + TIME_ZONE / 24.0);
    }

    // Tính kinh độ Mặt Trời
    private static double sunLongitude(double jd) {

        double t = (jd - 2451545.0) / 36525.0;
        double t2 = t * t;
        double dr = PI / 180.0;

        double m = 357.52910
                + 35999.05030 * t
                - 0.0001559 * t2
                - 0.00000048 * t * t2;

        double l0 = 280.46645
                + 36000.76983 * t
                + 0.0003032 * t2;

        double dl = (1.914600
                - 0.004817 * t
                - 0.000014 * t2)
                * Math.sin(m * dr);

        dl += (0.019993 - 0.000101 * t)
                * Math.sin(2 * m * dr);

        dl += 0.000290 * Math.sin(3 * m * dr);

        double longitude = (l0 + dl) * dr;

        longitude -= 2 * PI
                * Math.floor(longitude / (2 * PI));

        return longitude;
    }

    private static int sunSector(int julianDay) {

        return floor(sunLongitude(
                julianDay - 0.5
                        - TIME_ZONE / 24.0)
                / PI * 6);
    }

    // Xác định ngày đầu tháng 11 âm lịch
    private static int lunarMonth11(int year) {

        int offset = SolarCalendarUtils.toJulianDay(
                31, 12, year) - 2415021;

        int k = floor(offset / SYNODIC_MONTH);

        int nm = newMoonDay(k);

        if (sunSector(nm) >= 9) {
            nm = newMoonDay(k - 1);
        }

        return nm;
    }

    // Xác định vị trí tháng nhuận
    private static int leapMonthOffset(int a11) {

        int k = floor(
                0.5 + (a11 - EPOCH) / SYNODIC_MONTH);

        int i = 1;
        int arc = sunSector(newMoonDay(k + i));
        int last;

        do {
            last = arc;
            i++;
            arc = sunSector(newMoonDay(k + i));
        } while (arc != last && i < 14);

        return i - 1;
    }

    // Chuyển dương lịch sang âm lịch
    // Kết quả: [ngày, tháng, năm, nhuận]
    // Nhuận: 1 = có, 0 = không
    public static int[] convertSolarToLunar(
            int day, int month, int year) {

        if (!SolarCalendarUtils.isValidDate(
                day, month, year)
                || year < 1900 || year > 2100) {

            throw new IllegalArgumentException(
                    "Ngày ngoài phạm vi hỗ trợ");
        }

        int dayNumber = SolarCalendarUtils.toJulianDay(
                day, month, year);

        int k = floor(
                (dayNumber - EPOCH) / SYNODIC_MONTH);

        int monthStart = newMoonDay(k + 1);

        if (monthStart > dayNumber) {
            monthStart = newMoonDay(k);
        }

        int a11 = lunarMonth11(year);
        int b11 = a11;
        int lunarYear;

        if (a11 >= monthStart) {
            lunarYear = year;
            a11 = lunarMonth11(year - 1);
        } else {
            lunarYear = year + 1;
            b11 = lunarMonth11(year + 1);
        }

        int lunarDay = dayNumber - monthStart + 1;
        int diff = floor((monthStart - a11) / 29.0);

        int lunarMonth = diff + 11;
        int lunarLeap = 0;

        if (b11 - a11 > 365) {

            int leapDiff = leapMonthOffset(a11);

            if (diff >= leapDiff) {
                lunarMonth = diff + 10;

                if (diff == leapDiff) {
                    lunarLeap = 1;
                }
            }
        }

        if (lunarMonth > 12) {
            lunarMonth -= 12;
        }

        if (lunarMonth >= 11 && diff < 4) {
            lunarYear--;
        }

        return new int[]{
                lunarDay,
                lunarMonth,
                lunarYear,
                lunarLeap
        };
    }

    // Chuyển âm lịch sang dương lịch
    // Kết quả: [ngày, tháng, năm]
    public static int[] convertLunarToSolar(
            int day, int month, int year,
            boolean isLeapMonth) {

        if (day < 1 || day > 30
                || month < 1 || month > 12
                || year < 1899 || year > 2100) {

            throw new IllegalArgumentException(
                    "Ngày âm lịch không hợp lệ");
        }

        Calendar calendar = new GregorianCalendar(
                TimeZone.getTimeZone("Asia/Ho_Chi_Minh"));

        calendar.clear();

        calendar.set(
                Math.max(year, 1900),
                Calendar.JANUARY, 1);

        int lastYear = Math.min(year + 1, 2100);

        // Tìm ngày dương tương ứng với ngày âm
        while (calendar.get(Calendar.YEAR) <= lastYear) {

            int solarDay =
                    calendar.get(Calendar.DAY_OF_MONTH);

            int solarMonth =
                    calendar.get(Calendar.MONTH) + 1;

            int solarYear =
                    calendar.get(Calendar.YEAR);

            int[] lunar = convertSolarToLunar(
                    solarDay, solarMonth, solarYear);

            if (lunar[0] == day
                    && lunar[1] == month
                    && lunar[2] == year
                    && lunar[3] == (isLeapMonth ? 1 : 0)) {

                return new int[]{
                        solarDay, solarMonth, solarYear
                };
            }

            calendar.add(Calendar.DAY_OF_MONTH, 1);
        }

        throw new IllegalArgumentException(
                "Ngày âm lịch không tồn tại "
                        + "hoặc ngoài phạm vi hỗ trợ");
    }
}

