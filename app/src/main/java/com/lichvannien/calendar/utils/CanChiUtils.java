
package com.lichvannien.calendar.utils;

public final class CanChiUtils {

    private static final String[] CAN = {
            "Giáp", "Ất", "Bính", "Đinh", "Mậu",
            "Kỷ", "Canh", "Tân", "Nhâm", "Quý"
    };

    private static final String[] CHI = {
            "Tý", "Sửu", "Dần", "Mão",
            "Thìn", "Tỵ", "Ngọ", "Mùi",
            "Thân", "Dậu", "Tuất", "Hợi"
    };

    private CanChiUtils() {
    }

    // Can Chi năm âm lịch
    public static String getYearCanChi(int lunarYear) {
        return CAN[(lunarYear + 6) % 10]
                + " "
                + CHI[(lunarYear + 8) % 12];
    }

    // Can Chi tháng âm lịch
    public static String getMonthCanChi(
            int lunarMonth, int lunarYear) {

        if (lunarMonth < 1 || lunarMonth > 12) {
            throw new IllegalArgumentException(
                    "Tháng âm lịch không hợp lệ");
        }

        return CAN[(lunarYear * 12 + lunarMonth + 3) % 10]
                + " "
                + CHI[(lunarMonth + 1) % 12];
    }

    // Can Chi ngày
    public static String getDayCanChi(int julianDay) {
        return CAN[(julianDay + 9) % 10]
                + " "
                + CHI[(julianDay + 1) % 12];
    }
}

