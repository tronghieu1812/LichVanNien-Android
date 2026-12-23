
package com.lichvannien;

import com.lichvannien.calendar.utils.LunarCalendarUtils;

import org.junit.Test;

import static org.junit.Assert.assertArrayEquals;

public class LunarCalendarUtilsTest {

    @Test
    public void testTet2024() {
        assertArrayEquals(
                new int[]{1, 1, 2024, 0},
                LunarCalendarUtils.convertSolarToLunar(
                        10, 2, 2024)
        );
    }

    @Test
    public void testTet2025() {
        assertArrayEquals(
                new int[]{1, 1, 2025, 0},
                LunarCalendarUtils.convertSolarToLunar(
                        29, 1, 2025)
        );
    }

    @Test
    public void testTet2026() {
        assertArrayEquals(
                new int[]{1, 1, 2026, 0},
                LunarCalendarUtils.convertSolarToLunar(
                        17, 2, 2026)
        );
    }

    @Test
    public void testTet2027() {
        assertArrayEquals(
                new int[]{1, 1, 2027, 0},
                LunarCalendarUtils.convertSolarToLunar(
                        6, 2, 2027)
        );
    }

    @Test
    public void testLeapMonth2025() {
        assertArrayEquals(
                new int[]{1, 6, 2025, 1},
                LunarCalendarUtils.convertSolarToLunar(
                        25, 7, 2025)
        );
    }

    @Test
    public void testLunarToSolar() {
        assertArrayEquals(
                new int[]{17, 2, 2026},
                LunarCalendarUtils.convertLunarToSolar(
                        1, 1, 2026, false)
        );
    }

    @Test
    public void testLeapMonthToSolar() {
        assertArrayEquals(
                new int[]{25, 7, 2025},
                LunarCalendarUtils.convertLunarToSolar(
                        1, 6, 2025, true)
        );
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidSolarDate() {
        LunarCalendarUtils.convertSolarToLunar(
                31, 2, 2026);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidLeapMonth() {
        LunarCalendarUtils.convertLunarToSolar(
                1, 1, 2026, true);
    }
}
