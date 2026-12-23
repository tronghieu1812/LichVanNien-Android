package com.lichvannien.calendar.adapter;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.lichvannien.R;
import com.lichvannien.calendar.model.CalendarDay;
import com.lichvannien.calendar.utils.CalendarEventUtils;
import com.lichvannien.calendar.utils.DayTypeUtils;
import com.lichvannien.calendar.utils.SolarCalendarUtils;
import com.lichvannien.utilities.Holiday;
import com.lichvannien.utilities.HolidayUtils;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;

public class CalendarAdapter
        extends RecyclerView.Adapter<CalendarAdapter.DayViewHolder> {

    private final List<CalendarDay> days = new ArrayList<>();

    private final Map<Integer, List<Holiday>> holidayCache =
            new HashMap<>();

    // Tap hop cac ngay co su kien ca nhan
    private final Set<String> eventDates = new HashSet<>();

    private final OnDayClickListener listener;

    public interface OnDayClickListener {
        void onDayClick(CalendarDay day);
    }

    public CalendarAdapter(OnDayClickListener listener) {
        this.listener = listener;
    }

    public void setDays(List<CalendarDay> newDays) {
        days.clear();
        days.addAll(newDays);
        notifyDataSetChanged();
    }

    // Cap nhat danh sach ngay co su kien
    public void setEventDates(Set<String> newEventDates) {

        eventDates.clear();

        if (newEventDates != null) {
            eventDates.addAll(newEventDates);
        }

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public DayViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_calendar_day, parent, false);

        return new DayViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull DayViewHolder holder,
            int position) {

        CalendarDay day = days.get(position);
        Context context = holder.itemView.getContext();

        // Khoi phuc trang thai khi RecyclerView tai su dung o
        holder.itemView.setBackgroundColor(Color.TRANSPARENT);
        holder.itemView.setAlpha(1f);

        holder.tvSolarDay.setTextColor(holder.defaultSolarColor);
        holder.tvLunarDay.setTextColor(holder.defaultLunarColor);

        holder.dot.setVisibility(View.INVISIBLE);
        holder.eventDot.setVisibility(View.INVISIBLE);

        // O trong ngoai pham vi nam ho tro
        if (day == null) {

            holder.tvSolarDay.setText("");
            holder.tvLunarDay.setText("");

            holder.itemView.setOnClickListener(null);
            holder.itemView.setClickable(false);

            return;
        }

        holder.itemView.setClickable(true);

        // Hien thi ngay duong
        holder.tvSolarDay.setText(
                String.valueOf(day.getSolarDay())
        );

        // Hien thi ngay am
        String lunarText;

        if (day.getLunarDay() == 1) {

            lunarText = day.getLunarDay()
                    + "/" + day.getLunarMonth();

            if (day.isLeapMonth()) {
                lunarText += "N";
            }

        } else {

            lunarText = String.valueOf(day.getLunarDay());
        }

        holder.tvLunarDay.setText(lunarText);

        // Kiem tra Chu nhat
        Calendar calendar = Calendar.getInstance(
                TimeZone.getTimeZone("Asia/Ho_Chi_Minh")
        );

        calendar.clear();

        calendar.set(
                day.getSolarYear(),
                day.getSolarMonth() - 1,
                day.getSolarDay()
        );

        int holidayColor = ContextCompat.getColor(
                context,
                R.color.calendar_holiday_text
        );

        if (calendar.get(Calendar.DAY_OF_WEEK)
                == Calendar.SUNDAY) {

            holder.tvSolarDay.setTextColor(holidayColor);
        }

        // Phan biet ngay le am va duong
        boolean solarHoliday = false;
        boolean lunarHoliday = false;

        List<Holiday> holidays =
                getHolidays(day.getSolarYear());

        for (Holiday holiday : holidays) {

            if (holiday.getDay() == day.getSolarDay()
                    && holiday.getMonth() == day.getSolarMonth()
                    && holiday.getYear() == day.getSolarYear()) {

                if (holiday.isLunar()) {
                    lunarHoliday = true;
                } else {
                    solarHoliday = true;
                }
            }
        }

        // Le duong lich
        if (solarHoliday) {
            holder.tvSolarDay.setTextColor(holidayColor);
        }

        // Le am lich
        if (lunarHoliday) {
            holder.tvLunarDay.setTextColor(holidayColor);
        }

        // Phan loai hoang dao va hac dao
        int julianDay = SolarCalendarUtils.toJulianDay(
                day.getSolarDay(),
                day.getSolarMonth(),
                day.getSolarYear()
        );

        DayTypeUtils.DayInfo dayInfo =
                DayTypeUtils.getDayTypeInfo(
                        day.getLunarDay(),
                        day.getLunarMonth(),
                        day.getLunarYear(),
                        julianDay
                );

        if ("Ngày Hoàng Đạo (Tốt)".equals(dayInfo.dayType)) {

            showDot(
                    holder.dot,
                    ContextCompat.getColor(
                            context,
                            R.color.calendar_hoang_dao_text
                    )
            );

        } else if ("Ngày Hắc Đạo (Xấu)".equals(dayInfo.dayType)) {

            showDot(
                    holder.dot,
                    ContextCompat.getColor(
                            context,
                            R.color.calendar_hac_dao_text
                    )
            );
        }

        // Kiem tra ngay co su kien ca nhan
        boolean hasPersonalEvent =
                CalendarEventUtils.hasEvent(
                        eventDates,
                        day.getSolarDay(),
                        day.getSolarMonth(),
                        day.getSolarYear()
                );

        if (hasPersonalEvent) {

            showDot(
                    holder.eventDot,
                    Color.parseColor("#2563EB")
            );
        }

        // Ngay ngoai thang hien thi mo
        if (!day.isCurrentMonth()) {
            holder.itemView.setAlpha(0.35f);
        }

        // Vien xanh duong cho ngay hom nay
        if (day.isToday()) {

            GradientDrawable background =
                    new GradientDrawable();

            background.setColor(Color.TRANSPARENT);
            background.setCornerRadius(dp(context, 8));

            background.setStroke(
                    dp(context, 2),
                    getPrimaryColor(context)
            );

            holder.itemView.setBackground(background);
        }

        // Bam vao ngay de mo lich ngay
        holder.itemView.setOnClickListener(v -> {

            if (listener != null) {
                listener.onDayClick(day);
            }
        });
    }

    private List<Holiday> getHolidays(int year) {

        if (!holidayCache.containsKey(year)) {

            holidayCache.put(
                    year,
                    HolidayUtils.getHolidays(year)
            );
        }

        return holidayCache.get(year);
    }

    private void showDot(View dot, int color) {

        GradientDrawable drawable = new GradientDrawable();

        drawable.setShape(GradientDrawable.OVAL);
        drawable.setColor(color);

        dot.setBackground(drawable);
        dot.setVisibility(View.VISIBLE);
    }

    private int getPrimaryColor(Context context) {

        android.util.TypedValue value =
                new android.util.TypedValue();

        if (context.getTheme().resolveAttribute(
                androidx.appcompat.R.attr.colorPrimary,
                value,
                true)) {

            if (value.resourceId != 0) {

                return ContextCompat.getColor(
                        context,
                        value.resourceId
                );
            }

            return value.data;
        }

        return Color.parseColor("#2563EB");
    }

    private int dp(Context context, int value) {

        return Math.round(
                value * context.getResources()
                        .getDisplayMetrics().density
        );
    }

    @Override
    public int getItemCount() {
        return days.size();
    }

    public static class DayViewHolder
            extends RecyclerView.ViewHolder {

        TextView tvSolarDay;
        TextView tvLunarDay;

        View dot;
        View eventDot;

        int defaultSolarColor;
        int defaultLunarColor;

        public DayViewHolder(@NonNull View itemView) {

            super(itemView);

            tvSolarDay = itemView.findViewById(
                    R.id.tvMonthSolarDay
            );

            tvLunarDay = itemView.findViewById(
                    R.id.tvMonthLunarDay
            );

            dot = itemView.findViewById(
                    R.id.viewDayTypeDot
            );

            eventDot = itemView.findViewById(
                    R.id.viewPersonalEventDot
            );

            defaultSolarColor =
                    tvSolarDay.getCurrentTextColor();

            defaultLunarColor =
                    tvLunarDay.getCurrentTextColor();
        }
    }
}
