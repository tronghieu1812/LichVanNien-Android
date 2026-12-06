
package com.lichvannien.utilities;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.lichvannien.R;
import com.lichvannien.calendar.utils.LunarCalendarUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class HolidayAdapter extends
        RecyclerView.Adapter<HolidayAdapter.HolidayViewHolder> {

    private final List<Holiday> holidays = new ArrayList<>();

    // Cap nhat danh sach ngay le
    public void setHolidays(List<Holiday> newHolidays) {

        holidays.clear();
        holidays.addAll(newHolidays);

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public HolidayViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_holiday, parent, false);

        return new HolidayViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull HolidayViewHolder holder, int position) {

        Holiday holiday = holidays.get(position);

        int day = holiday.getDay();
        int month = holiday.getMonth();
        int year = holiday.getYear();

        // Hien thi ngay duong lich trong o mau xanh
        holder.tvHolidayDay.setText(
                String.format(Locale.US, "%02d", day)
        );

        holder.tvHolidayMonth.setText(
                "THG " + month
        );

        // Hien thi ten ngay le
        holder.tvHolidayName.setText(
                holiday.getName()
        );

        // Dinh dang ngay duong lich
        String solarDate = String.format(
                Locale.US,
                "%02d/%02d/%04d",
                day,
                month,
                year
        );

        holder.tvHolidayDate.setText(
                "Dương lịch: " + solarDate
        );

        // Chuyen ngay duong lich sang am lich
        try {

            int[] lunar = LunarCalendarUtils
                    .convertSolarToLunar(day, month, year);

            String lunarDate = String.format(
                    Locale.US,
                    "%02d/%02d/%04d",
                    lunar[0],
                    lunar[1],
                    lunar[2]
            );

            // Hien thi thang nhuan neu co
            if (lunar[3] == 1) {
                lunarDate += " (nhuận)";
            }

            holder.tvHolidayType.setText(
                    "Âm lịch: " + lunarDate
            );

        } catch (IllegalArgumentException e) {

            holder.tvHolidayType.setText(
                    "Âm lịch: --"
            );
        }

        // Phan loai ngay le
        String holidayType = holiday.isLunar()
                ? "Lễ âm lịch"
                : "Lễ dương lịch";

        // Hien thi loai ngay le va mo ta
        holder.tvHolidayDescription.setText(
                holidayType + "\n"
                        + holiday.getDescription()
        );
    }

    @Override
    public int getItemCount() {
        return holidays.size();
    }

    // Anh xa giao dien tung ngay le
    public static class HolidayViewHolder
            extends RecyclerView.ViewHolder {

        TextView tvHolidayDay;
        TextView tvHolidayMonth;
        TextView tvHolidayName;
        TextView tvHolidayDate;
        TextView tvHolidayType;
        TextView tvHolidayDescription;

        public HolidayViewHolder(@NonNull View itemView) {
            super(itemView);

            tvHolidayDay = itemView.findViewById(
                    R.id.tvHolidayDay);

            tvHolidayMonth = itemView.findViewById(
                    R.id.tvHolidayMonth);

            tvHolidayName = itemView.findViewById(
                    R.id.tvHolidayName);

            tvHolidayDate = itemView.findViewById(
                    R.id.tvHolidayDate);

            tvHolidayType = itemView.findViewById(
                    R.id.tvHolidayType);

            tvHolidayDescription = itemView.findViewById(
                    R.id.tvHolidayDescription);
        }
    }
}
