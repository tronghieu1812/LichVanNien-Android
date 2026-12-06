
package com.lichvannien.utilities;

import com.lichvannien.calendar.utils.LunarCalendarUtils;
import com.lichvannien.calendar.utils.SolarCalendarUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Calendar;
import java.util.TimeZone;

public final class HolidayUtils {

    private HolidayUtils() {
    }

    // Lay danh sach ngay le theo nam duong lich
    public static List<Holiday> getHolidays(int year) {

        if (year < 1900 || year > 2100) {
            throw new IllegalArgumentException(
                    "Nam ngoai pham vi ho tro"
            );
        }

        List<Holiday> holidays = new ArrayList<>();

        // Them ngay le duong lich
        addSolarHolidays(holidays, year);

        // Them ngay le am lich
        addLunarHolidays(holidays, year);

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

    // Danh sach ngay le duong lich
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

    // Them ngay le am lich trong nam duong lich
    private static void addLunarHolidays(
            List<Holiday> holidays, int year) {

        Calendar calendar = Calendar.getInstance(
                TimeZone.getTimeZone("Asia/Ho_Chi_Minh")
        );

        calendar.clear();
        calendar.set(year, Calendar.JANUARY, 1);

        // Duyet tung ngay trong nam
        while (calendar.get(Calendar.YEAR) == year) {

            int day = calendar.get(Calendar.DAY_OF_MONTH);
            int month = calendar.get(Calendar.MONTH) + 1;

            // Chuyen ngay duong sang ngay am
            int[] lunar = LunarCalendarUtils
                    .convertSolarToLunar(day, month, year);

            int lunarDay = lunar[0];
            int lunarMonth = lunar[1];
            boolean isLeapMonth = lunar[3] == 1;

            // Khong lap lai ngay le trong thang nhuan
            if (!isLeapMonth) {

                addLunarHolidayByDate(
                        holidays,
                        day, month, year,
                        lunarDay, lunarMonth
                );
            }

            // Kiem tra ngay cuoi nam am lich
            if (lunarMonth == 12 && lunarDay >= 29) {

                Calendar nextDate = (Calendar) calendar.clone();

                nextDate.add(Calendar.DAY_OF_MONTH, 1);

                int nextYear = nextDate.get(Calendar.YEAR);

                if (nextYear <= 2100) {

                    int[] nextLunar = LunarCalendarUtils
                            .convertSolarToLunar(
                                    nextDate.get(Calendar.DAY_OF_MONTH),
                                    nextDate.get(Calendar.MONTH) + 1,
                                    nextYear
                            );

                    // Neu ngay mai la mung 1 Tet
                    // thi hom nay la ngay Giao thua
                    if (nextLunar[0] == 1
                            && nextLunar[1] == 1
                            && nextLunar[3] == 0) {

                        holidays.add(new Holiday(
                                "Giao thừa",
                                day, month, year, true,
                                "Ngày cuối cùng của năm âm lịch"
                        ));
                    }
                }
            }

            calendar.add(Calendar.DAY_OF_MONTH, 1);
        }
    }

    // Xac dinh ngay le dua tren ngay thang am lich
    private static void addLunarHolidayByDate(
            List<Holiday> holidays,
            int day, int month, int year,
            int lunarDay, int lunarMonth) {

        String name = null;
        String description = null;

        if (lunarMonth == 1 && lunarDay == 1) {

            name = "Tết Nguyên đán";
            description = "Mùng 1 tháng Giêng âm lịch";

        } else if (lunarMonth == 1 && lunarDay == 2) {

            name = "Mùng 2 Tết";
            description = "Mùng 2 tháng Giêng âm lịch";

        } else if (lunarMonth == 1 && lunarDay == 3) {

            name = "Mùng 3 Tết";
            description = "Mùng 3 tháng Giêng âm lịch";

        } else if (lunarMonth == 1 && lunarDay == 15) {

            name = "Tết Nguyên tiêu";
            description = "Rằm tháng Giêng âm lịch";

        } else if (lunarMonth == 3 && lunarDay == 10) {

            name = "Giỗ Tổ Hùng Vương";
            description = "Mùng 10 tháng 3 âm lịch";

        } else if (lunarMonth == 4 && lunarDay == 15) {

            name = "Lễ Phật đản";
            description = "Rằm tháng 4 âm lịch";

        } else if (lunarMonth == 5 && lunarDay == 5) {

            name = "Tết Đoan ngọ";
            description = "Mùng 5 tháng 5 âm lịch";

        } else if (lunarMonth == 7 && lunarDay == 15) {

            name = "Lễ Vu Lan";
            description = "Rằm tháng 7 âm lịch";

        } else if (lunarMonth == 8 && lunarDay == 15) {

            name = "Tết Trung thu";
            description = "Rằm tháng 8 âm lịch";

        } else if (lunarMonth == 9 && lunarDay == 9) {

            name = "Tết Trùng cửu";
            description = "Mùng 9 tháng 9 âm lịch";

        } else if (lunarMonth == 10 && lunarDay == 15) {

            name = "Tết Hạ nguyên";
            description = "Rằm tháng 10 âm lịch";

        } else if (lunarMonth == 12 && lunarDay == 23) {

            name = "Ông Công, ông Táo";
            description = "Ngày 23 tháng Chạp âm lịch";
        }

        if (name != null) {

            holidays.add(new Holiday(
                    name,
                    day, month, year,
                    true,
                    description
            ));
        }
    }

    // Tra cuu ten ngay le theo ngay duong lich
    public static String getHolidayName(
            int day, int month, int year) {

        if (!SolarCalendarUtils.isValidDate(day, month, year)
                || year < 1900 || year > 2100) {
            return "";
        }

        List<Holiday> holidays = new ArrayList<>();

        // Kiem tra ngay le duong lich
        addSolarHolidays(holidays, year);

        // Chuyen ngay dang tra cuu sang am lich
        int[] lunar = LunarCalendarUtils
                .convertSolarToLunar(day, month, year);

        if (lunar[3] == 0) {

            addLunarHolidayByDate(
                    holidays,
                    day, month, year,
                    lunar[0], lunar[1]
            );
        }

        // Kiem tra Giao thua
        if (lunar[1] == 12 && lunar[0] >= 29) {

            Calendar nextDate = Calendar.getInstance(
                    TimeZone.getTimeZone("Asia/Ho_Chi_Minh")
            );

            nextDate.clear();
            nextDate.set(year, month - 1, day);
            nextDate.add(Calendar.DAY_OF_MONTH, 1);

            int nextYear = nextDate.get(Calendar.YEAR);

            if (nextYear <= 2100) {

                int[] nextLunar = LunarCalendarUtils
                        .convertSolarToLunar(
                                nextDate.get(Calendar.DAY_OF_MONTH),
                                nextDate.get(Calendar.MONTH) + 1,
                                nextYear
                        );

                if (nextLunar[0] == 1
                        && nextLunar[1] == 1
                        && nextLunar[3] == 0) {

                    holidays.add(new Holiday(
                            "Giao thừa",
                            day, month, year, true,
                            "Ngày cuối cùng của năm âm lịch"
                    ));
                }
            }
        }

        StringBuilder result = new StringBuilder();

        for (Holiday holiday : holidays) {

            if (holiday.getDay() == day
                    && holiday.getMonth() == month
                    && holiday.getYear() == year) {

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
