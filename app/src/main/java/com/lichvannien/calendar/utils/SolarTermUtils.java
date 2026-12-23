
package com.lichvannien.calendar.utils;

public final class SolarTermUtils {

    private static final double TIME_ZONE = 7.0;

    private SolarTermUtils() {
    }

    // 24 tiet khi theo kinh do Mat Troi
    private static final String[] SOLAR_TERMS = {
            "Xuân phân",
            "Thanh minh",
            "Cốc vũ",
            "Lập hạ",
            "Tiểu mãn",
            "Mang chủng",
            "Hạ chí",
            "Tiểu thử",
            "Đại thử",
            "Lập thu",
            "Xử thử",
            "Bạch lộ",
            "Thu phân",
            "Hàn lộ",
            "Sương giáng",
            "Lập đông",
            "Tiểu tuyết",
            "Đại tuyết",
            "Đông chí",
            "Tiểu hàn",
            "Đại hàn",
            "Lập xuân",
            "Vũ thủy",
            "Kinh trập"
    };

    // Tinh kinh do bieu kien cua Mat Troi
    private static double getSunLongitude(double jd) {

        double t = (jd - 2451545.0) / 36525.0;

        double t2 = t * t;

        double m = 357.52911
                + 35999.05029 * t
                - 0.0001537 * t2;

        double l0 = 280.46646
                + 36000.76983 * t
                + 0.0003032 * t2;

        double mRad = Math.toRadians(m);

        double c =
                (1.914602 - 0.004817 * t
                        - 0.000014 * t2)
                        * Math.sin(mRad)

                        + (0.019993 - 0.000101 * t)
                        * Math.sin(2 * mRad)

                        + 0.000289 * Math.sin(3 * mRad);

        double trueLongitude = l0 + c;

        double omega = 125.04 - 1934.136 * t;

        double longitude = trueLongitude
                - 0.00569
                - 0.00478 * Math.sin(
                Math.toRadians(omega)
        );

        longitude = longitude % 360.0;

        if (longitude < 0) {
            longitude += 360.0;
        }

        return longitude;
    }

    // Xac dinh vi tri tiet khi
    public static int getSolarTermIndex(
            int day,
            int month,
            int year
    ) {

        int julianDay = SolarCalendarUtils.toJulianDay(
                day, month, year
        );

        // Tinh tai 12 gio trua theo gio Viet Nam
        double jd = julianDay - TIME_ZONE / 24.0;

        double longitude = getSunLongitude(jd);

        return (int) Math.floor(longitude / 15.0);
    }

    // Lay ten tiet khi
    public static String getSolarTerm(
            int day,
            int month,
            int year
    ) {

        int index = getSolarTermIndex(day, month, year);

        return SOLAR_TERMS[index];
    }
}

