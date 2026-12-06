package com.lichvannien.utilities;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.lichvannien.R;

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

        holder.tvHolidayDay.setText(
                String.format(Locale.getDefault(),
                        "%02d", holiday.getDay())
        );

        holder.tvHolidayMonth.setText(
                "THG " + holiday.getMonth()
        );

        holder.tvHolidayName.setText(
                holiday.getName()
        );

        String date = String.format(
                Locale.getDefault(),
                "%02d/%02d/%04d",
                holiday.getDay(),
                holiday.getMonth(),
                holiday.getYear()
        );

        holder.tvHolidayDate.setText(date);

        holder.tvHolidayType.setText(
                holiday.isLunar()
                        ? "Âm lịch"
                        : "Dương lịch"
        );

        holder.tvHolidayDescription.setText(
                holiday.getDescription()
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