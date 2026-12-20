package com.lichvannien.calendar.utils;

public final class DayTypeUtils {

    private static final String[] TRUC_NAMES = {
            "Trực Kiến", "Trực Trừ", "Trực Mãn", "Trực Bình",
            "Trực Định", "Trực Chấp", "Trực Phá", "Trực Nguy",
            "Trực Thành", "Trực Thu", "Trực Khai", "Trực Bế"
    };

    public static class DayInfo {
        public String dayType;
        public String trucName;

        public DayInfo(String dayType, String trucName) {
            this.dayType = dayType;
            this.trucName = trucName;
        }
    }

    private DayTypeUtils() {
    }

    public static DayInfo getDayTypeInfo(int lunarDay, int lunarMonth, int lunarYear, int julianDay) {
        int monthChiIndex = (lunarMonth + 1) % 12;
        int dayChiIndex = (julianDay + 1) % 12;

        int trucIndex = (dayChiIndex - monthChiIndex + 12) % 12;
        String truc = TRUC_NAMES[trucIndex];

        String dayType;
        switch (trucIndex) {
            case 0: // Kiến
            case 1: // Trừ
            case 2: // Mãn
            case 4: // Định
            case 8: // Thành
            case 10: // Khai
                dayType = "Ngày Hoàng Đạo (Tốt)";
                break;
            case 6: // Phá
            case 7: // Nguy
            case 11: // Bế
                dayType = "Ngày Hắc Đạo (Xấu)";
                break;
            default: // Bình, Chấp, Thu
                dayType = "Ngày Bình Thường";
                break;
        }

        return new DayInfo(dayType, truc);
    }
}
