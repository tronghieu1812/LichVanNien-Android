package com.lichvannien.utilities;

import com.lichvannien.calendar.utils.LunarCalendarUtils;

import java.util.Calendar;
import java.util.GregorianCalendar;

public class TetCountdownUtils {

    public static class TetInfo {
        public int daysRemaining;
        public String tetSolarDateStr;

        public TetInfo(int daysRemaining, String tetSolarDateStr) {
            this.daysRemaining = daysRemaining;
            this.tetSolarDateStr = tetSolarDateStr;
        }
    }

    public static TetInfo getTetCountdown() {
        Calendar today = Calendar.getInstance();
        int currentYear = today.get(Calendar.YEAR);

        int[] tetSolar = null;
        for (int y = currentYear; y <= currentYear + 1; y++) {
            try {
                int[] solar = LunarCalendarUtils.convertLunarToSolar(1, 1, y, false);
                Calendar tetCal = new GregorianCalendar(solar[2], solar[1] - 1, solar[0]);
                if (!tetCal.before(clearTime(today)) || isSameDay(tetCal, today)) {
                    tetSolar = solar;
                    break;
                }
            } catch (Exception e) {
                // ignore
            }
        }

        if (tetSolar == null) {
            try {
                tetSolar = LunarCalendarUtils.convertLunarToSolar(1, 1, currentYear + 1, false);
            } catch (Exception e) {
                tetSolar = new int[]{6, 2, 2027};
            }
        }

        Calendar tetCal = new GregorianCalendar(tetSolar[2], tetSolar[1] - 1, tetSolar[0]);
        long diffMillis = tetCal.getTimeInMillis() - clearTime(today).getTimeInMillis();
        int days = (int) (diffMillis / (24 * 60 * 60 * 1000));
        if (days < 0) days = 0;

        String dateStr = String.format("%02d/%02d/%d", tetSolar[0], tetSolar[1], tetSolar[2]);
        return new TetInfo(days, dateStr);
    }

    public static String getNextFullMoon() {
        return getNextLunarDateStr(15, "Ngày rằm");
    }

    public static String getNextFirstDay() {
        return getNextLunarDateStr(1, "Mùng 1");
    }

    private static String getNextLunarDateStr(int targetLunarDay, String prefix) {
        Calendar cal = Calendar.getInstance();
        for (int i = 0; i < 40; i++) {
            try {
                int[] lunar = LunarCalendarUtils.convertSolarToLunar(
                        cal.get(Calendar.DAY_OF_MONTH),
                        cal.get(Calendar.MONTH) + 1,
                        cal.get(Calendar.YEAR)
                );
                if (lunar[0] == targetLunarDay) {
                    return String.format("%s: %02d/%02d/%d", prefix,
                            cal.get(Calendar.DAY_OF_MONTH),
                            cal.get(Calendar.MONTH) + 1,
                            cal.get(Calendar.YEAR));
                }
            } catch (Exception e) {
                // ignore
            }
            cal.add(Calendar.DAY_OF_MONTH, 1);
        }
        return prefix + ": --/--/----";
    }

    private static Calendar clearTime(Calendar c) {
        Calendar clone = (Calendar) c.clone();
        clone.set(Calendar.HOUR_OF_DAY, 0);
        clone.set(Calendar.MINUTE, 0);
        clone.set(Calendar.SECOND, 0);
        clone.set(Calendar.MILLISECOND, 0);
        return clone;
    }

    private static boolean isSameDay(Calendar c1, Calendar c2) {
        return c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR) &&
                c1.get(Calendar.DAY_OF_YEAR) == c2.get(Calendar.DAY_OF_YEAR);
    }
}
