package com.lichvannien.calendar.utils;

import android.content.Context;

import com.lichvannien.events.DatabaseHelper;
import com.lichvannien.events.EventModel;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class CalendarEventUtils {

    private CalendarEventUtils() {
    }

    // Chuyen ngay thang nam sang dinh dang cua database
    public static String formatDate(int day, int month, int year) {
        return String.format(
                Locale.US,
                "%04d-%02d-%02d",
                year,
                month,
                day
        );
    }

    // Lay toan bo su kien tu database cua TV2
    public static List<EventModel> getAllEvents(Context context) {

        DatabaseHelper databaseHelper =
                new DatabaseHelper(context.getApplicationContext());

        try {
            return databaseHelper.getAllEvents();
        } finally {
            databaseHelper.close();
        }
    }

    // Lay danh sach su kien cua mot ngay cu the
    public static List<EventModel> getEventsForDate(
            Context context,
            int day,
            int month,
            int year
    ) {

        String selectedDate = formatDate(day, month, year);

        List<EventModel> result = new ArrayList<>();

        for (EventModel event : getAllEvents(context)) {

            if (selectedDate.equals(event.getEventDate())) {
                result.add(event);
            }
        }

        return result;
    }

    // Lay tap hop cac ngay co su kien
    public static Set<String> getEventDates(Context context) {

        Set<String> eventDates = new HashSet<>();

        for (EventModel event : getAllEvents(context)) {

            String date = event.getEventDate();

            if (date != null && !date.isEmpty()) {
                eventDates.add(date);
            }
        }

        return eventDates;
    }

    // Kiem tra mot ngay co su kien hay khong
    public static boolean hasEvent(
            Set<String> eventDates,
            int day,
            int month,
            int year
    ) {

        return eventDates != null
                && eventDates.contains(formatDate(day, month, year));
    }
}

