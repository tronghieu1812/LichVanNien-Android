
package com.lichvannien.calendar.utils;

public final class DayTypeUtils {

    // Quy ước địa chi:
    // Tý = 0, Sửu = 1, Dần = 2, Mão = 3
    // Thìn = 4, Tỵ = 5, Ngọ = 6, Mùi = 7
    // Thân = 8, Dậu = 9, Tuất = 10, Hợi = 11

    private static final String[] TRUC_NAMES = {
            "Trực Kiến", "Trực Trừ",
            "Trực Mãn", "Trực Bình",
            "Trực Định", "Trực Chấp",
            "Trực Phá", "Trực Nguy",
            "Trực Thành", "Trực Thu",
            "Trực Khai", "Trực Bế"
    };

    // Bảng ngày hoàng đạo theo tháng âm lịch
    private static final int[][] HOANG_DAO = {
            {0, 1, 5, 7},    // Tháng 1 và 7
            {2, 3, 7, 9},    // Tháng 2 và 8
            {4, 5, 9, 11},   // Tháng 3 và 9
            {6, 7, 11, 1},   // Tháng 4 và 10
            {8, 9, 1, 3},    // Tháng 5 và 11
            {10, 11, 3, 5}   // Tháng 6 và 12
    };

    // Bảng ngày hắc đạo theo tháng âm lịch
    private static final int[][] HAC_DAO = {
            {6, 3, 11, 9},   // Tháng 1 và 7
            {8, 5, 11, 1},   // Tháng 2 và 8
            {10, 7, 3, 1},   // Tháng 3 và 9
            {0, 9, 3, 5},    // Tháng 4 và 10
            {2, 11, 7, 5},   // Tháng 5 và 11
            {4, 1, 7, 9}     // Tháng 6 và 12
    };

    public static class DayInfo {

        public String dayType;
        public String trucName;

        public DayInfo(
                String dayType,
                String trucName) {

            this.dayType = dayType;
            this.trucName = trucName;
        }
    }

    private DayTypeUtils() {
    }

    public static DayInfo getDayTypeInfo(
            int lunarDay,
            int lunarMonth,
            int lunarYear,
            int julianDay) {

        // Kiểm tra tháng âm lịch
        if (lunarMonth < 1 || lunarMonth > 12) {
            throw new IllegalArgumentException(
                    "Tháng âm lịch không hợp lệ"
            );
        }

        // Xác định địa chi của ngày
        int dayChiIndex =
                Math.floorMod(julianDay + 1, 12);

        // Xác định nhóm tháng âm lịch
        int monthIndex = (lunarMonth - 1) % 6;

        // Giữ lại cách tính Trực hiện tại
        int monthChiIndex = (lunarMonth + 1) % 12;

        int trucIndex = Math.floorMod(
                dayChiIndex - monthChiIndex, 12
        );

        String trucName = TRUC_NAMES[trucIndex];

        // Phân loại ngày theo bảng địa chi
        String dayType;

        if (contains(
                HOANG_DAO[monthIndex],
                dayChiIndex)) {

            dayType = "Ngày Hoàng Đạo (Tốt)";

        } else if (contains(
                HAC_DAO[monthIndex],
                dayChiIndex)) {

            dayType = "Ngày Hắc Đạo (Xấu)";

        } else {

            dayType = "Ngày Bình Thường";
        }

        return new DayInfo(dayType, trucName);
    }

    // Kiểm tra địa chi có thuộc danh sách không
    private static boolean contains(
            int[] values,
            int target) {

        for (int value : values) {
            if (value == target) {
                return true;
            }
        }

        return false;
    }
}
