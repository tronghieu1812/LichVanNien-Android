package com.lichvannien.calendar.fragment;

import android.app.DatePickerDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.lichvannien.R;
import com.lichvannien.calendar.model.CalendarDay;
import com.lichvannien.calendar.utils.CalendarEventUtils;
import com.lichvannien.calendar.utils.CanChiUtils;
import com.lichvannien.calendar.utils.DayTypeUtils;
import com.lichvannien.calendar.utils.SolarCalendarUtils;
import com.lichvannien.calendar.utils.SolarTermUtils;
import com.lichvannien.events.EventModel;
import com.lichvannien.utilities.HolidayUtils;
import com.lichvannien.utilities.Holiday;

import java.util.Calendar;
import java.util.List;
import java.util.TimeZone;

public class DayCalendarFragment extends Fragment {

    private TextView tvWeekday;
    private TextView tvSolarDay;
    private TextView tvSolarMonthYear;

    private TextView tvLunarDate;
    private TextView tvLunarMonth;

    private TextView tvDayCanChi;
    private TextView tvMonthCanChi;
    private TextView tvYearCanChi;

    private TextView tvHolidayName;
    private TextView tvDayStatus;
    private TextView tvSolarTerm;

    private View layoutSolarTerm;

    // CAC THANH PHAN SU KIEN CA NHAN
    private TextView tvEventCount;
    private TextView tvEmptyEvents;
    private LinearLayout layoutCalendarEvents;

    private int defaultSolarDayColor;
    private int defaultLunarDayColor;

    private final Calendar selectedDate =
            Calendar.getInstance(
                    TimeZone.getTimeZone("Asia/Ho_Chi_Minh")
            );

    public DayCalendarFragment() {
        super(R.layout.fragment_day_calendar);
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState
    ) {

        super.onViewCreated(view, savedInstanceState);

        // Anh xa giao dien lich ngay
        tvWeekday = view.findViewById(R.id.tvWeekday);
        tvSolarDay = view.findViewById(R.id.tvSolarDay);
        tvSolarMonthYear =
                view.findViewById(R.id.tvSolarMonthYear);

        tvLunarDate = view.findViewById(R.id.tvLunarDate);
        tvLunarMonth = view.findViewById(R.id.tvLunarMonth);

        tvDayCanChi = view.findViewById(R.id.tvDayCanChi);
        tvMonthCanChi = view.findViewById(R.id.tvMonthCanChi);
        tvYearCanChi = view.findViewById(R.id.tvYearCanChi);

        tvHolidayName = view.findViewById(R.id.tvHolidayName);
        tvDayStatus = view.findViewById(R.id.tvDayStatus);

        tvSolarTerm = view.findViewById(R.id.tvSolarTerm);
        layoutSolarTerm = view.findViewById(R.id.layoutSolarTerm);

        // Anh xa giao dien su kien ca nhan
        tvEventCount = view.findViewById(R.id.tvEventCount);
        tvEmptyEvents = view.findViewById(R.id.tvEmptyEvents);
        layoutCalendarEvents =
                view.findViewById(R.id.layoutCalendarEvents);

        defaultSolarDayColor = tvSolarDay.getCurrentTextColor();
        defaultLunarDayColor = tvLunarDate.getCurrentTextColor();

        // Khoi phuc ngay da chon
        if (savedInstanceState != null) {

            selectedDate.setTimeInMillis(
                    savedInstanceState.getLong(
                            "selected_date",
                            selectedDate.getTimeInMillis()
                    )
            );

        } else if (getArguments() != null) {

            // Nhan ngay duoc chon tu lich thang
            Bundle args = getArguments();

            int day = args.getInt(
                    "day",
                    selectedDate.get(Calendar.DAY_OF_MONTH)
            );

            int month = args.getInt(
                    "month",
                    selectedDate.get(Calendar.MONTH) + 1
            );

            int year = args.getInt(
                    "year",
                    selectedDate.get(Calendar.YEAR)
            );

            selectedDate.set(year, month - 1, day);
        }

        // Su kien chuyen doi lich ngay va lich thang
        view.findViewById(R.id.btnSwitchToDay)
                .setOnClickListener(v -> {
                    // Dang o man hinh lich ngay
                });

        view.findViewById(R.id.btnSwitchToMonth)
                .setOnClickListener(v -> openMonthCalendar());

        // Su kien cac nut
        view.findViewById(R.id.btnPreviousDay)
                .setOnClickListener(v -> changeDay(-1));

        view.findViewById(R.id.btnNextDay)
                .setOnClickListener(v -> changeDay(1));

        view.findViewById(R.id.btnSelectDate)
                .setOnClickListener(v -> openDatePicker());

        view.findViewById(R.id.btnToday)
                .setOnClickListener(v -> showToday());

        updateCalendar();
    }

    // Cap nhat su kien khi quay lai man hinh lich
    @Override
    public void onResume() {

        super.onResume();

        if (getView() != null) {

            int day = selectedDate.get(Calendar.DAY_OF_MONTH);
            int month = selectedDate.get(Calendar.MONTH) + 1;
            int year = selectedDate.get(Calendar.YEAR);

            updatePersonalEvents(day, month, year);
        }
    }

    // Mo man hinh lich thang
    private void openMonthCalendar() {

        int day = selectedDate.get(Calendar.DAY_OF_MONTH);
        int month = selectedDate.get(Calendar.MONTH) + 1;
        int year = selectedDate.get(Calendar.YEAR);

        MonthCalendarFragment fragment =
                MonthCalendarFragment.newInstance(
                        day,
                        month,
                        year
                );

        getParentFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }

    // Cap nhat noi dung lich ngay
    private void updateCalendar() {

        int day = selectedDate.get(Calendar.DAY_OF_MONTH);
        int month = selectedDate.get(Calendar.MONTH) + 1;
        int year = selectedDate.get(Calendar.YEAR);

        CalendarDay calendarDay =
                new CalendarDay(day, month, year);

        int julianDay =
                SolarCalendarUtils.toJulianDay(day, month, year);

        String weekday =
                SolarCalendarUtils.getDayOfWeek(day, month, year);

        String dayCanChi =
                CanChiUtils.getDayCanChi(julianDay);

        String monthCanChi =
                CanChiUtils.getMonthCanChi(
                        calendarDay.getLunarMonth(),
                        calendarDay.getLunarYear()
                );

        String yearCanChi =
                CanChiUtils.getYearCanChi(
                        calendarDay.getLunarYear()
                );

        // Duong lich
        tvWeekday.setText(weekday);
        tvSolarDay.setText(String.valueOf(day));

        tvSolarMonthYear.setText(
                "Tháng " + month + " năm " + year
        );

        // Am lich
        tvLunarDate.setText(
                String.valueOf(calendarDay.getLunarDay())
        );

        String lunarMonth =
                "Tháng " + calendarDay.getLunarMonth();

        if (calendarDay.isLeapMonth()) {
            lunarMonth += " (nhuận)";
        }

        tvLunarMonth.setText(lunarMonth);

        // Can Chi
        tvYearCanChi.setText("Năm " + yearCanChi);
        tvMonthCanChi.setText("Tháng " + monthCanChi);
        tvDayCanChi.setText("Ngày " + dayCanChi);

        // Ngay le
        updateHoliday(day, month, year);

        // To mau do cho ngay le am lich
        updateLunarHolidayColor(day, month, year);

        // Hoang dao, hac dao
        updateDayType(calendarDay, julianDay);

        // Tiet khi
        updateSolarTerm(day, month, year);

        // Su kien ca nhan
        updatePersonalEvents(day, month, year);
    }

    // ==========================================
    // HIEN THI SU KIEN CA NHAN TRONG NGAY
    // ==========================================

    private void updatePersonalEvents(
            int day,
            int month,
            int year
    ) {

        // Kiem tra giao dien da duoc khoi tao
        if (layoutCalendarEvents == null
                || tvEventCount == null
                || tvEmptyEvents == null
                || !isAdded()) {
            return;
        }

        // Xoa danh sach cua ngay truoc
        layoutCalendarEvents.removeAllViews();

        try {

            // Lay du lieu tu database cua TV2
            List<EventModel> events =
                    CalendarEventUtils.getEventsForDate(
                            requireContext(),
                            day,
                            month,
                            year
                    );

            // Hien thi so luong su kien
            tvEventCount.setText(
                    events.size() + " sự kiện"
            );

            // Neu ngay nay khong co su kien
            if (events.isEmpty()) {

                tvEmptyEvents.setText(
                        "Không có sự kiện trong ngày"
                );

                tvEmptyEvents.setVisibility(View.VISIBLE);
                layoutCalendarEvents.setVisibility(View.GONE);

                return;
            }

            // Neu co su kien
            tvEmptyEvents.setVisibility(View.GONE);
            layoutCalendarEvents.setVisibility(View.VISIBLE);

            LayoutInflater inflater =
                    LayoutInflater.from(requireContext());

            for (EventModel event : events) {

                View eventView = inflater.inflate(
                        R.layout.item_calendar_event,
                        layoutCalendarEvents,
                        false
                );

                View viewEventColor =
                        eventView.findViewById(
                                R.id.viewEventColor
                        );

                TextView tvTitle =
                        eventView.findViewById(
                                R.id.tvCalendarEventTitle
                        );

                TextView tvTime =
                        eventView.findViewById(
                                R.id.tvCalendarEventTime
                        );

                TextView tvReminder =
                        eventView.findViewById(
                                R.id.tvCalendarEventReminder
                        );

                // Ten su kien
                tvTitle.setText(event.getTitle());

                // Thoi gian su kien
                String eventTime = event.getEventTime();

                if (eventTime == null
                        || eventTime.trim().isEmpty()) {

                    tvTime.setText("Không đặt giờ");

                } else {

                    tvTime.setText(eventTime);
                }

                // Mau phan loai su kien
                int eventColor = Color.parseColor("#2563EB");

                String color = event.getColor();

                if (color != null && !color.trim().isEmpty()) {

                    try {
                        eventColor = Color.parseColor(color);
                    } catch (IllegalArgumentException e) {
                        // Su dung mau mac dinh neu mau khong hop le
                    }
                }

                viewEventColor.setBackgroundColor(eventColor);

                // Trang thai nhac nho
                tvReminder.setVisibility(
                        event.isReminder()
                                ? View.VISIBLE
                                : View.GONE
                );

                // Them su kien vao danh sach
                layoutCalendarEvents.addView(eventView);
            }

        } catch (RuntimeException e) {

            Log.e(
                    "DayCalendarFragment",
                    "Khong the tai su kien ca nhan",
                    e
            );

            layoutCalendarEvents.removeAllViews();
            layoutCalendarEvents.setVisibility(View.GONE);

            tvEventCount.setText("—");

            tvEmptyEvents.setText(
                    "Không thể tải sự kiện"
            );

            tvEmptyEvents.setVisibility(View.VISIBLE);
        }
    }

    // Su dung thuat toan phan loai ngay
    private void updateDayType(
            CalendarDay calendarDay,
            int julianDay
    ) {

        DayTypeUtils.DayInfo dayInfo =
                DayTypeUtils.getDayTypeInfo(
                        calendarDay.getLunarDay(),
                        calendarDay.getLunarMonth(),
                        calendarDay.getLunarYear(),
                        julianDay
                );

        if ("Ngày Hoàng Đạo (Tốt)".equals(dayInfo.dayType)) {

            tvDayStatus.setText("Ngày hoàng đạo");

            tvDayStatus.setTextColor(
                    ContextCompat.getColor(
                            requireContext(),
                            R.color.calendar_hoang_dao_text
                    )
            );

            tvDayStatus.setVisibility(View.VISIBLE);

        } else if ("Ngày Hắc Đạo (Xấu)".equals(dayInfo.dayType)) {

            tvDayStatus.setText("Ngày hắc đạo");

            tvDayStatus.setTextColor(
                    ContextCompat.getColor(
                            requireContext(),
                            R.color.calendar_hac_dao_text
                    )
            );

            tvDayStatus.setVisibility(View.VISIBLE);

        } else {

            // An noi dung nhung van giu khoang trong
            tvDayStatus.setText("");
            tvDayStatus.setVisibility(View.INVISIBLE);
        }
    }

    // Hien thi tiet khi
    private void updateSolarTerm(
            int day,
            int month,
            int year
    ) {

        String solarTerm =
                SolarTermUtils.getSolarTerm(day, month, year);

        tvSolarTerm.setText(solarTerm);
        layoutSolarTerm.setVisibility(View.VISIBLE);
    }

    // Hien thi ngay le am lich va duong lich
    private void updateHoliday(
            int day,
            int month,
            int year
    ) {

        String holidayName =
                HolidayUtils.getHolidayName(day, month, year);

        if (!holidayName.isEmpty()) {

            // Hai ngay ky niem duoc hien thi mau cam
            boolean isMemorial =
                    holidayName.equals("Ngày Thương binh - Liệt sĩ")
                            || holidayName.equals(
                            "Ngày thành lập Quân đội nhân dân Việt Nam"
                    );

            int colorId = isMemorial
                    ? R.color.calendar_memorial_text
                    : R.color.calendar_holiday_text;

            int backgroundId = isMemorial
                    ? R.drawable.bg_calendar_memorial
                    : R.drawable.bg_calendar_holiday;

            int holidayColor = ContextCompat.getColor(
                    requireContext(),
                    colorId
            );

            tvHolidayName.setText(holidayName);
            tvHolidayName.setTextColor(holidayColor);
            tvHolidayName.setBackgroundResource(backgroundId);

            tvHolidayName.setVisibility(View.VISIBLE);

            tvSolarDay.setTextColor(holidayColor);

        } else {

            tvHolidayName.setText("");

            // Khong co ngay le: an nhung giu khoang trong
            tvHolidayName.setVisibility(View.INVISIBLE);

            tvSolarDay.setTextColor(defaultSolarDayColor);
        }
    }

    // To mau do cho ngay le am lich
    private void updateLunarHolidayColor(
            int day,
            int month,
            int year
    ) {

        tvLunarDate.setTextColor(defaultLunarDayColor);

        for (Holiday holiday : HolidayUtils.getHolidays(year)) {

            if (holiday.isLunar()
                    && holiday.getDay() == day
                    && holiday.getMonth() == month
                    && holiday.getYear() == year) {

                tvLunarDate.setTextColor(
                        ContextCompat.getColor(
                                requireContext(),
                                R.color.calendar_holiday_text
                        )
                );

                break;
            }
        }
    }

    // Chuyen ngay
    private void changeDay(int amount) {

        Calendar nextDate =
                (Calendar) selectedDate.clone();

        nextDate.add(Calendar.DAY_OF_MONTH, amount);

        int year = nextDate.get(Calendar.YEAR);

        if (year < 1900 || year > 2100) {
            return;
        }

        selectedDate.setTimeInMillis(
                nextDate.getTimeInMillis()
        );

        updateCalendar();
    }

    // Quay ve hom nay
    private void showToday() {

        int[] today = SolarCalendarUtils.getToday();

        selectedDate.set(
                today[2],
                today[1] - 1,
                today[0]
        );

        updateCalendar();
    }

    // Chon ngay bat ky
    private void openDatePicker() {

        DatePickerDialog dialog =
                new DatePickerDialog(
                        requireContext(),
                        (view, year, month, day) -> {

                            selectedDate.set(year, month, day);
                            updateCalendar();

                        },
                        selectedDate.get(Calendar.YEAR),
                        selectedDate.get(Calendar.MONTH),
                        selectedDate.get(Calendar.DAY_OF_MONTH)
                );

        Calendar minDate = Calendar.getInstance();
        minDate.clear();
        minDate.set(1900, Calendar.JANUARY, 1);

        Calendar maxDate = Calendar.getInstance();
        maxDate.clear();
        maxDate.set(2100, Calendar.DECEMBER, 31);

        dialog.getDatePicker().setMinDate(
                minDate.getTimeInMillis()
        );

        dialog.getDatePicker().setMaxDate(
                maxDate.getTimeInMillis()
        );

        dialog.show();
    }

    @Override
    public void onSaveInstanceState(
            @NonNull Bundle outState
    ) {

        super.onSaveInstanceState(outState);

        outState.putLong(
                "selected_date",
                selectedDate.getTimeInMillis()
        );
    }

    @Override
    public void onDestroyView() {

        super.onDestroyView();

        tvEventCount = null;
        tvEmptyEvents = null;
        layoutCalendarEvents = null;
    }
}
