package com.lichvannien.utilities;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class HolidayUtils {

    private HolidayUtils() {
    }

    // Lay danh sach ngay le theo nam
    public static List<Holiday> getHolidays(int year) {

        List<Holiday> holidays = new ArrayList<>();

        // Them ngay le duong lich
        addSolarHolidays(holidays, year);

        // Ngay le am lich se duoc tich hop sau

        // Sap xep theo thang va ngay
        Collections.sort(holidays, (h1, h2) -> {

            if (h1.getMonth() != h2.getMonth()) {
                return Integer.compare(
                        h1.getMonth(),
                        h2.getMonth()
                );
            }

            return Integer.compare(
                    h1.getDay(),
                    h2.getDay()
            );
        });

        return holidays;
    }

    // Danh sach ngay le va ngay ky niem duong lich
    private static void addSolarHolidays(
            List<Holiday> holidays, int year) {

        holidays.add(new Holiday(
                "Tết Dương lịch",
                1, 1, year, false,
                "Ngày đầu tiên của năm dương lịch"
        ));

        holidays.add(new Holiday(
                "Lễ Tình nhân",
                14, 2, year, false,
                "Ngày Valentine"
        ));

        holidays.add(new Holiday(
                "Quốc tế Phụ nữ",
                8, 3, year, false,
                "Ngày Quốc tế Phụ nữ"
        ));

        holidays.add(new Holiday(
                "Ngày Giải phóng miền Nam",
                30, 4, year, false,
                "Ngày Giải phóng miền Nam, thống nhất đất nước"
        ));

        holidays.add(new Holiday(
                "Quốc tế Lao động",
                1, 5, year, false,
                "Ngày Quốc tế Lao động"
        ));

        holidays.add(new Holiday(
                "Quốc tế Thiếu nhi",
                1, 6, year, false,
                "Ngày dành cho thiếu nhi"
        ));

        holidays.add(new Holiday(
                "Ngày Gia đình Việt Nam",
                28, 6, year, false,
                "Ngày tôn vinh giá trị gia đình"
        ));

        holidays.add(new Holiday(
                "Ngày Thương binh - Liệt sĩ",
                27, 7, year, false,
                "Ngày tưởng nhớ và tri ân"
        ));

        holidays.add(new Holiday(
                "Quốc khánh",
                2, 9, year, false,
                "Ngày Quốc khánh Việt Nam"
        ));

        holidays.add(new Holiday(
                "Ngày Phụ nữ Việt Nam",
                20, 10, year, false,
                "Ngày tôn vinh phụ nữ Việt Nam"
        ));

        holidays.add(new Holiday(
                "Ngày Nhà giáo Việt Nam",
                20, 11, year, false,
                "Ngày tri ân các thầy cô giáo"
        ));

        holidays.add(new Holiday(
                "Ngày thành lập Quân đội nhân dân Việt Nam",
                22, 12, year, false,
                "Ngày truyền thống Quân đội nhân dân Việt Nam"
        ));

        holidays.add(new Holiday(
                "Lễ Giáng sinh",
                25, 12, year, false,
                "Ngày lễ Giáng sinh"
        ));
    }

    // Tra cuu ngay le theo ngay duong lich
    public static String getHolidayName(
            int day, int month, int year) {

        StringBuilder result = new StringBuilder();

        for (Holiday holiday : getHolidays(year)) {

            if (holiday.getDay() == day
                    && holiday.getMonth() == month) {

                if (result.length() > 0) {
                    result.append(", ");
                }

                result.append(holiday.getName());
            }
        }

        return result.toString();
    }

    // Kiem tra mot ngay co phai ngay le hay khong
    public static boolean isHoliday(
            int day, int month, int year) {

        return !getHolidayName(day, month, year).isEmpty();
    }
}