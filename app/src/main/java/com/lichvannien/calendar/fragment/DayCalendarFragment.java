package com.lichvannien.calendar.fragment;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.lichvannien.R;
import com.lichvannien.calendar.model.CalendarDay;
import com.lichvannien.calendar.utils.CanChiUtils;
import com.lichvannien.calendar.utils.DayTypeUtils;
import com.lichvannien.calendar.utils.SolarCalendarUtils;

import java.util.Calendar;
import java.util.TimeZone;

public class DayCalendarFragment extends Fragment {

    private TextView tvWeekday;
    private TextView tvSolarDay;
    private TextView tvSolarMonthYear;
    private TextView tvLunarDate;
    private TextView tvLunarYear;
    private TextView tvDayCanChi;
    private TextView tvMonthCanChi;
    private TextView tvYearCanChi;
    private TextView tvDayType;

    private final Calendar selectedDate =
            Calendar.getInstance(
                    TimeZone.getTimeZone("Asia/Ho_Chi_Minh"));

    public DayCalendarFragment() {
        super(R.layout.fragment_day_calendar);
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        // Ánh xạ các thành phần giao diện
        tvWeekday = view.findViewById(R.id.tvWeekday);
        tvSolarDay = view.findViewById(R.id.tvSolarDay);
        tvSolarMonthYear = view.findViewById(R.id.tvSolarMonthYear);
        tvLunarDate = view.findViewById(R.id.tvLunarDate);
        tvLunarYear = view.findViewById(R.id.tvLunarYear);
        tvDayCanChi = view.findViewById(R.id.tvDayCanChi);
        tvMonthCanChi = view.findViewById(R.id.tvMonthCanChi);
        tvYearCanChi = view.findViewById(R.id.tvYearCanChi);
        tvDayType = view.findViewById(R.id.tvDayType);

        // Khôi phục ngày đã chọn khi xoay màn hình
        // hoặc thay đổi giao diện sáng/tối
        if (savedInstanceState != null) {
            selectedDate.setTimeInMillis(
                    savedInstanceState.getLong(
                            "selected_date",
                            selectedDate.getTimeInMillis()));
        }

        // Chuyển sang ngày trước
        view.findViewById(R.id.btnPreviousDay)
                .setOnClickListener(v -> changeDay(-1));

        // Chuyển sang ngày sau
        view.findViewById(R.id.btnNextDay)
                .setOnClickListener(v -> changeDay(1));

        // Chọn ngày bất kỳ
        view.findViewById(R.id.btnSelectDate)
                .setOnClickListener(v -> openDatePicker());

        // Quay về ngày hôm nay
        view.findViewById(R.id.btnToday)
                .setOnClickListener(v -> showToday());

        updateCalendar();
    }

    // Hiển thị thông tin ngày đang chọn
    private void updateCalendar() {

        int day = selectedDate.get(Calendar.DAY_OF_MONTH);
        int month = selectedDate.get(Calendar.MONTH) + 1;
        int year = selectedDate.get(Calendar.YEAR);

        CalendarDay calendarDay =
                new CalendarDay(day, month, year);

        int julianDay =
                SolarCalendarUtils.toJulianDay(
                        day, month, year);

        String weekday =
                SolarCalendarUtils.getDayOfWeek(
                        day, month, year);

        String dayCanChi =
                CanChiUtils.getDayCanChi(julianDay);

        String monthCanChi =
                CanChiUtils.getMonthCanChi(
                        calendarDay.getLunarMonth(),
                        calendarDay.getLunarYear());

        String yearCanChi =
                CanChiUtils.getYearCanChi(
                        calendarDay.getLunarYear());

        DayTypeUtils.DayInfo dayTypeInfo =
                DayTypeUtils.getDayTypeInfo(
                        calendarDay.getLunarDay(),
                        calendarDay.getLunarMonth(),
                        calendarDay.getLunarYear(),
                        julianDay);

        // Hiển thị dương lịch
        tvWeekday.setText(weekday);

        tvSolarDay.setText(String.valueOf(day));

        tvSolarMonthYear.setText(
                "Tháng " + month + " năm " + year);

        // Hiển thị âm lịch
        String lunarDate =
                calendarDay.getLunarDay()
                        + "/"
                        + calendarDay.getLunarMonth();

        if (calendarDay.isLeapMonth()) {
            lunarDate += " (nhuận)";
        }

        tvLunarDate.setText(lunarDate);

        tvLunarYear.setText(
                "Năm " + calendarDay.getLunarYear()
                        + " - " + yearCanChi);

        // Hiển thị loại ngày (Hoàng đạo / Hắc đạo / Bình thường)
        if (tvDayType != null) {
            tvDayType.setText(dayTypeInfo.dayType + " (" + dayTypeInfo.trucName + ")");
        }

        // Hiển thị Can Chi
        tvDayCanChi.setText(
                "Can Chi ngày: " + dayCanChi);

        tvMonthCanChi.setText(
                "Can Chi tháng: " + monthCanChi);

        tvYearCanChi.setText(
                "Can Chi năm: " + yearCanChi);
    }

    // Chuyển ngày trước hoặc ngày sau
    private void changeDay(int amount) {

        Calendar nextDate =
                (Calendar) selectedDate.clone();

        nextDate.add(Calendar.DAY_OF_MONTH, amount);

        int year = nextDate.get(Calendar.YEAR);

        // Giới hạn phạm vi thuật toán âm lịch
        if (year < 1900 || year > 2100) {
            return;
        }

        selectedDate.setTimeInMillis(
                nextDate.getTimeInMillis());

        updateCalendar();
    }

    // Quay về hôm nay
    private void showToday() {

        int[] today = SolarCalendarUtils.getToday();

        selectedDate.set(
                today[2],
                today[1] - 1,
                today[0]);

        updateCalendar();
    }

    // Mở hộp thoại chọn ngày
    private void openDatePicker() {

        DatePickerDialog dialog =
                new DatePickerDialog(
                        requireContext(),
                        (view, year, month, day) -> {

                            selectedDate.set(
                                    year, month, day);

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
                minDate.getTimeInMillis());

        dialog.getDatePicker().setMaxDate(
                maxDate.getTimeInMillis());

        dialog.show();
    }

    // Lưu ngày đang chọn
    @Override
    public void onSaveInstanceState(
            @NonNull Bundle outState) {

        super.onSaveInstanceState(outState);

        outState.putLong(
                "selected_date",
                selectedDate.getTimeInMillis());
    }
}
