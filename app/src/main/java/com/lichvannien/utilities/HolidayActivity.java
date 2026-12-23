package com.lichvannien.utilities;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.ChipGroup;
import com.lichvannien.R;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class HolidayActivity extends AppCompatActivity {

    private ImageButton btnBack;
    private ImageButton btnPreviousYear;
    private ImageButton btnNextYear;

    private TextView tvSelectedYear;
    private TextView tvHolidayCount;
    private TextView tvEmptyHoliday;

    private ChipGroup chipGroupHoliday;
    private RecyclerView rvHolidays;

    private HolidayAdapter holidayAdapter;

    private int selectedYear;
    private int selectedFilter = R.id.chipAll;

    private static final int MIN_YEAR = 1900;
    private static final int MAX_YEAR = 2100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_holiday);

        selectedYear = Calendar.getInstance()
                .get(Calendar.YEAR);

        if (savedInstanceState != null) {
            selectedYear = savedInstanceState.getInt(
                    "selectedYear", selectedYear);

            selectedFilter = savedInstanceState.getInt(
                    "selectedFilter", R.id.chipAll);
        }

        initViews();
        setupRecyclerView();

        chipGroupHoliday.check(selectedFilter);

        setupListeners();
        loadHolidays();
    }

    // Anh xa giao dien
    private void initViews() {

        btnBack = findViewById(R.id.btnBack);

        btnPreviousYear = findViewById(
                R.id.btnPreviousYear);

        btnNextYear = findViewById(
                R.id.btnNextYear);

        tvSelectedYear = findViewById(
                R.id.tvSelectedYear);

        tvHolidayCount = findViewById(
                R.id.tvHolidayCount);

        tvEmptyHoliday = findViewById(
                R.id.tvEmptyHoliday);

        chipGroupHoliday = findViewById(
                R.id.chipGroupHoliday);

        rvHolidays = findViewById(
                R.id.rvHolidays);
    }

    // Khoi tao RecyclerView
    private void setupRecyclerView() {

        holidayAdapter = new HolidayAdapter();

        rvHolidays.setLayoutManager(
                new LinearLayoutManager(this)
        );

        rvHolidays.setAdapter(holidayAdapter);
    }

    // Xu ly su kien nguoi dung
    private void setupListeners() {

        btnBack.setOnClickListener(v -> finish());

        // Chuyen ve nam truoc
        btnPreviousYear.setOnClickListener(v -> {

            if (selectedYear > MIN_YEAR) {
                selectedYear--;
                loadHolidays();
            }
        });

        // Chuyen sang nam tiep theo
        btnNextYear.setOnClickListener(v -> {

            if (selectedYear < MAX_YEAR) {
                selectedYear++;
                loadHolidays();
            }
        });

        // Loc ngay le
        chipGroupHoliday.setOnCheckedStateChangeListener(
                (group, checkedIds) -> {

                    if (!checkedIds.isEmpty()) {

                        selectedFilter = checkedIds.get(0);

                        loadHolidays();
                    }
                }
        );
    }

    // Tai danh sach ngay le theo nam va bo loc
    private void loadHolidays() {

        tvSelectedYear.setText(
                String.valueOf(selectedYear)
        );

        btnPreviousYear.setEnabled(
                selectedYear > MIN_YEAR);

        btnNextYear.setEnabled(
                selectedYear < MAX_YEAR);

        List<Holiday> allHolidays =
                HolidayUtils.getHolidays(selectedYear);

        List<Holiday> filteredHolidays =
                new ArrayList<>();

        for (Holiday holiday : allHolidays) {

            if (selectedFilter == R.id.chipSolar) {

                if (!holiday.isLunar()) {
                    filteredHolidays.add(holiday);
                }

            } else if (selectedFilter == R.id.chipLunar) {

                if (holiday.isLunar()) {
                    filteredHolidays.add(holiday);
                }

            } else {

                filteredHolidays.add(holiday);
            }
        }

        holidayAdapter.setHolidays(filteredHolidays);

        tvHolidayCount.setText(
                filteredHolidays.size()
                        + " ngày lễ và ngày kỷ niệm"
        );

        // Xu ly khi danh sach rong
        if (filteredHolidays.isEmpty()) {

            rvHolidays.setVisibility(View.GONE);

            tvEmptyHoliday.setVisibility(View.VISIBLE);

            if (selectedFilter == R.id.chipLunar) {

                tvEmptyHoliday.setText(
                        "Dữ liệu ngày lễ âm lịch chưa được tích hợp"
                );

            } else {

                tvEmptyHoliday.setText(
                        "Không có dữ liệu ngày lễ"
                );
            }

        } else {

            rvHolidays.setVisibility(View.VISIBLE);

            tvEmptyHoliday.setVisibility(View.GONE);
        }

        rvHolidays.scrollToPosition(0);
    }

    // Luu trang thai khi Activity duoc tao lai
    @Override
    protected void onSaveInstanceState(Bundle outState) {

        outState.putInt("selectedYear", selectedYear);

        outState.putInt("selectedFilter", selectedFilter);

        super.onSaveInstanceState(outState);
    }
}