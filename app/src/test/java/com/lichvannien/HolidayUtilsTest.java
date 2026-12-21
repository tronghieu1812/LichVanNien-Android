
package com.lichvannien;

import com.lichvannien.utilities.Holiday;
import com.lichvannien.utilities.HolidayUtils;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class HolidayUtilsTest {

    // Kiem tra Tet Duong lich
    @Test
    public void testNewYear() {
        assertTrue(
                HolidayUtils.getHolidayName(1, 1, 2026)
                        .contains("Tết Dương lịch")
        );
    }

    // Kiem tra ngay Quoc khanh
    @Test
    public void testNationalDay() {
        assertTrue(
                HolidayUtils.isHoliday(2, 9, 2026)
        );
    }

    // Kiem tra Tet Nguyen dan 2026
    @Test
    public void testLunarNewYear2026() {
        assertTrue(
                HolidayUtils.getHolidayName(17, 2, 2026)
                        .contains("Tết Nguyên đán")
        );
    }

    // Kiem tra Tet Nguyen dan 2027
    @Test
    public void testLunarNewYear2027() {
        assertTrue(
                HolidayUtils.getHolidayName(6, 2, 2027)
                        .contains("Tết Nguyên đán")
        );
    }

    // Kiem tra Giao thua thang Chap 29 ngay
    @Test
    public void testNewYearsEve2026() {
        assertTrue(
                HolidayUtils.getHolidayName(16, 2, 2026)
                        .contains("Giao thừa")
        );
    }

    // Kiem tra Giao thua thang Chap 30 ngay
    @Test
    public void testNewYearsEve2024() {
        assertTrue(
                HolidayUtils.getHolidayName(9, 2, 2024)
                        .contains("Giao thừa")
        );
    }

    // Kiem tra ngay khong phai ngay le
    @Test
    public void testNormalDay() {
        assertFalse(
                HolidayUtils.isHoliday(12, 3, 2026)
        );
    }

    // Kiem tra so luong ngay le duong lich
    @Test
    public void testSolarHolidayCount() {

        int count = 0;

        for (Holiday holiday : HolidayUtils.getHolidays(2026)) {
            if (!holiday.isLunar()) {
                count++;
            }
        }

        assertEquals(13, count);
    }

    // Kiem tra so luong ngay le am lich
    @Test
    public void testLunarHolidayCount() {

        int count = 0;

        for (Holiday holiday : HolidayUtils.getHolidays(2026)) {
            if (holiday.isLunar()) {
                count++;
            }
        }

        assertEquals(13, count);
    }

    // Kiem tra sap xep ngay le
    @Test
    public void testHolidayOrder() {

        List<Holiday> holidays =
                HolidayUtils.getHolidays(2026);

        for (int i = 1; i < holidays.size(); i++) {

            Holiday previous = holidays.get(i - 1);
            Holiday current = holidays.get(i);

            int previousDate =
                    previous.getMonth() * 100
                            + previous.getDay();

            int currentDate =
                    current.getMonth() * 100
                            + current.getDay();

            assertTrue(previousDate <= currentDate);
        }
    }

    // Kiem tra ngay le thuoc dung nam tra cuu
    @Test
    public void testHolidayYear() {

        for (Holiday holiday : HolidayUtils.getHolidays(2027)) {
            assertEquals(2027, holiday.getYear());
        }
    }

    // Khong lap lai Tet Trung thu trong thang nhuan
    @Test
    public void testLeapMonth2025() {

        int count = 0;

        for (Holiday holiday : HolidayUtils.getHolidays(2025)) {
            if (holiday.getName().contains("Tết Trung thu")) {
                count++;
            }
        }

        assertEquals(1, count);
    }
}
