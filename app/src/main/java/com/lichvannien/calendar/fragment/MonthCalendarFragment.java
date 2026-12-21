package com.lichvannien.calendar.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.lichvannien.R;
import com.lichvannien.calendar.adapter.CalendarAdapter;
import com.lichvannien.calendar.model.CalendarDay;
import com.lichvannien.calendar.utils.CalendarEventUtils;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Set;
import java.util.TimeZone;

public class MonthCalendarFragment extends Fragment {

    private static final int MIN_YEAR = 1900;
    private static final int MAX_YEAR = 2100;

    private TextView tvMonthYear;
    private CalendarAdapter calendarAdapter;

    private final Calendar selectedDate =
            Calendar.getInstance(
                    TimeZone.getTimeZone("Asia/Ho_Chi_Minh")
            );

    public MonthCalendarFragment() {
        super(R.layout.fragment_month_calendar);
    }

    // Nhan ngay tu man hinh lich ngay
    public static MonthCalendarFragment newInstance(
            int day, int month, int year) {

        MonthCalendarFragment fragment =
                new MonthCalendarFragment();

        Bundle args = new Bundle();

        args.putInt("day", day);
        args.putInt("month", month);
        args.putInt("year", year);

        fragment.setArguments(args);

        return fragment;
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        tvMonthYear = view.findViewById(
                R.id.tvCalendarMonthYear
        );

        RecyclerView recyclerView =
                view.findViewById(R.id.rvMonthCalendar);

        // Khoi phuc trang thai
        if (savedInstanceState != null) {

            selectedDate.setTimeInMillis(
                    savedInstanceState.getLong(
                            "selected_date",
                            selectedDate.getTimeInMillis()
                    )
            );

        } else if (getArguments() != null) {

            Bundle args = getArguments();

            selectedDate.set(
                    args.getInt("year"),
                    args.getInt("month") - 1,
                    args.getInt("day")
            );
        }

        // Thiet lap luoi lich 7 cot
        recyclerView.setLayoutManager(
                new GridLayoutManager(requireContext(), 7)
        );

        recyclerView.setNestedScrollingEnabled(false);

        calendarAdapter = new CalendarAdapter(
                this::openDayCalendar
        );

        recyclerView.setAdapter(calendarAdapter);

        // Chuyen sang thang truoc
        view.findViewById(R.id.btnPreviousMonth)
                .setOnClickListener(v -> changeMonth(-1));

        // Chuyen sang thang sau
        view.findViewById(R.id.btnNextMonth)
                .setOnClickListener(v -> changeMonth(1));

        // Chuyen sang lich ngay
        view.findViewById(R.id.btnSwitchToDay)
                .setOnClickListener(v -> openSelectedDay());

        // Dang o man hinh lich thang
        view.findViewById(R.id.btnSwitchToMonth)
                .setOnClickListener(v -> { });

        updateCalendar();
    }

    // Tai lai su kien khi quay ve lich thang
    @Override
    public void onResume() {

        super.onResume();

        if (getView() != null && calendarAdapter != null) {
            refreshPersonalEvents();
        }
    }

    // Doc danh sach ngay co su kien tu SQLite
    private void refreshPersonalEvents() {

        if (!isAdded() || calendarAdapter == null) {
            return;
        }

        try {

            Set<String> eventDates =
                    CalendarEventUtils.getEventDates(
                            requireContext()
                    );

            Log.d("EVENT_DEBUG", "So ngay co su kien: " + eventDates.size());
            Log.d("EVENT_DEBUG", "Danh sach ngay: " + eventDates);

            calendarAdapter.setEventDates(eventDates);

        } catch (RuntimeException e) {

            Log.e(
                    "MonthCalendarFragment",
                    "Khong the tai su kien ca nhan",
                    e
            );
        }
    }

    // Cap nhat giao dien lich thang
    private void updateCalendar() {

        int month =
                selectedDate.get(Calendar.MONTH) + 1;

        int year =
                selectedDate.get(Calendar.YEAR);

        tvMonthYear.setText(
                "Tháng " + month + " năm " + year
        );

        calendarAdapter.setDays(
                generateCalendarDays(month, year)
        );
    }

    // Sinh danh sach ngay trong luoi lich
    private List<CalendarDay> generateCalendarDays(
            int month, int year) {

        List<CalendarDay> days = new ArrayList<>();

        Calendar calendar = Calendar.getInstance(
                TimeZone.getTimeZone("Asia/Ho_Chi_Minh")
        );

        calendar.clear();

        calendar.set(year, month - 1, 1);

        // Xac dinh thu cua ngay dau thang
        int firstDayOfWeek =
                calendar.get(Calendar.DAY_OF_WEEK);

        // Thu hai = 0, Chu nhat = 6
        int offset = (firstDayOfWeek + 5) % 7;

        // So ngay trong thang
        int daysInMonth =
                calendar.getActualMaximum(
                        Calendar.DAY_OF_MONTH
                );

        // Tong so o can hien thi
        int totalCells =
                ((offset + daysInMonth + 6) / 7) * 7;

        // Lui ve ngay dau tien cua luoi
        calendar.add(
                Calendar.DAY_OF_MONTH,
                -offset
        );

        for (int i = 0; i < totalCells; i++) {

            int cellDay =
                    calendar.get(Calendar.DAY_OF_MONTH);

            int cellMonth =
                    calendar.get(Calendar.MONTH) + 1;

            int cellYear =
                    calendar.get(Calendar.YEAR);

            // Khong hien thi ngay ngoai pham vi ho tro
            if (cellYear < MIN_YEAR
                    || cellYear > MAX_YEAR) {

                days.add(null);

            } else {

                CalendarDay calendarDay =
                        new CalendarDay(
                                cellDay,
                                cellMonth,
                                cellYear
                        );

                // Phan biet ngay trong va ngoai thang
                calendarDay.setCurrentMonth(
                        cellMonth == month
                                && cellYear == year
                );

                calendarDay.setSelected(
                        cellDay == selectedDate.get(
                                Calendar.DAY_OF_MONTH
                        )
                                && cellMonth == month
                                && cellYear == year
                );

                days.add(calendarDay);
            }

            calendar.add(
                    Calendar.DAY_OF_MONTH,
                    1
            );
        }

        return days;
    }

    // Chuyen thang truoc hoac thang sau
    private void changeMonth(int amount) {

        Calendar nextDate =
                (Calendar) selectedDate.clone();

        nextDate.add(Calendar.MONTH, amount);

        int year =
                nextDate.get(Calendar.YEAR);

        if (year < MIN_YEAR || year > MAX_YEAR) {
            return;
        }

        selectedDate.setTimeInMillis(
                nextDate.getTimeInMillis()
        );

        updateCalendar();
    }

    // Mo lich ngay khi bam vao mot o ngay
    private void openDayCalendar(CalendarDay day) {

        DayCalendarFragment fragment =
                new DayCalendarFragment();

        Bundle args = new Bundle();

        args.putInt("day", day.getSolarDay());
        args.putInt("month", day.getSolarMonth());
        args.putInt("year", day.getSolarYear());

        fragment.setArguments(args);

        getParentFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }

    // Chuyen sang lich ngay dang chon
    private void openSelectedDay() {

        CalendarDay day = new CalendarDay(
                selectedDate.get(Calendar.DAY_OF_MONTH),
                selectedDate.get(Calendar.MONTH) + 1,
                selectedDate.get(Calendar.YEAR)
        );

        openDayCalendar(day);
    }

    // Luu trang thai khi xoay man hinh
    @Override
    public void onSaveInstanceState(
            @NonNull Bundle outState) {

        super.onSaveInstanceState(outState);

        outState.putLong(
                "selected_date",
                selectedDate.getTimeInMillis()
        );
    }

    @Override
    public void onDestroyView() {

        super.onDestroyView();

        tvMonthYear = null;
        calendarAdapter = null;
    }
}
