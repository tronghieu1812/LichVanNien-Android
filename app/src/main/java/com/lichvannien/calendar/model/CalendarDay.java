
package com.lichvannien.calendar.model;

import com.lichvannien.calendar.utils.SolarCalendarUtils;
import com.lichvannien.calendar.utils.LunarCalendarUtils;
public class CalendarDay {

    private final int solarDay;
    private final int solarMonth;
    private final int solarYear;

    private int lunarDay;
    private int lunarMonth;
    private int lunarYear;

    private boolean leapMonth;
    private boolean today;
    private boolean selected;
    private boolean currentMonth;

    private String holidayName = "";

    public CalendarDay(int day, int month, int year) {

        if (!SolarCalendarUtils.isValidDate(
                day, month, year)) {
            throw new IllegalArgumentException(
                    "Ngày không hợp lệ");
        }

        this.solarDay = day;
        this.solarMonth = month;
        this.solarYear = year;
        this.currentMonth = true;

        int[] lunar = LunarCalendarUtils.convertSolarToLunar(
                day, month, year);

        setLunarDate(
                lunar[0],
                lunar[1],
                lunar[2],
                lunar[3] == 1
        );

        int[] now = SolarCalendarUtils.getToday();

        this.today = day == now[0]
                && month == now[1]
                && year == now[2];
    }

    public int getSolarDay() {
        return solarDay;
    }

    public int getSolarMonth() {
        return solarMonth;
    }

    public int getSolarYear() {
        return solarYear;
    }

    public int getLunarDay() {
        return lunarDay;
    }

    public int getLunarMonth() {
        return lunarMonth;
    }

    public int getLunarYear() {
        return lunarYear;
    }

    public void setLunarDate(
            int day, int month,
            int year, boolean leapMonth) {

        this.lunarDay = day;
        this.lunarMonth = month;
        this.lunarYear = year;
        this.leapMonth = leapMonth;
    }

    public boolean isLeapMonth() {
        return leapMonth;
    }

    public boolean isToday() {
        return today;
    }

    public boolean isSelected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    public boolean isCurrentMonth() {
        return currentMonth;
    }

    public void setCurrentMonth(boolean currentMonth) {
        this.currentMonth = currentMonth;
    }

    public String getHolidayName() {
        return holidayName;
    }

    public void setHolidayName(String holidayName) {
        this.holidayName =
                holidayName == null ? "" : holidayName;
    }

    public boolean isHoliday() {
        return !holidayName.isEmpty();
    }
}
