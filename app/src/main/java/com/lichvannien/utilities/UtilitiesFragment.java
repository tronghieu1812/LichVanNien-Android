package com.lichvannien.utilities;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SwitchCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.card.MaterialCardView;
import com.lichvannien.R;
import com.lichvannien.settings.SettingsManager;

public class UtilitiesFragment extends Fragment {

    private SettingsManager settingsManager;

    private MaterialCardView cardTetCountdown;
    private MaterialCardView cardHoliday;

    private TextView tvCountdownDays;
    private TextView tvTetDate;
    private TextView tvNextFullMoon;
    private TextView tvNextFirstDay;

    private SwitchCompat switchFullMoon;
    private SwitchCompat switchFirstDay;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_utilities,
                container,
                false
        );

        settingsManager = new SettingsManager(requireContext());

        initViews(view);
        loadSettings();
        setupListeners();

        return view;
    }

    // Anh xa cac thanh phan giao dien
    private void initViews(View view) {

        cardTetCountdown = view.findViewById(R.id.cardTetCountdown);
        cardHoliday = view.findViewById(R.id.cardHoliday);

        tvCountdownDays = view.findViewById(R.id.tvCountdownDays);
        tvTetDate = view.findViewById(R.id.tvTetDate);

        tvNextFullMoon = view.findViewById(R.id.tvNextFullMoon);
        tvNextFirstDay = view.findViewById(R.id.tvNextFirstDay);

        switchFullMoon = view.findViewById(R.id.switchFullMoon);
        switchFirstDay = view.findViewById(R.id.switchFirstDay);
    }

    // Doc trang thai cai dat da luu
    private void loadSettings() {

        switchFullMoon.setChecked(
                settingsManager.isFullMoonEnabled()
        );

        switchFirstDay.setChecked(
                settingsManager.isFirstDayEnabled()
        );
    }

    // Xu ly su kien nguoi dung
    private void setupListeners() {

        // Mo man hinh dem nguoc den Tet
        cardTetCountdown.setOnClickListener(v -> {

            Intent intent = new Intent(
                    requireContext(),
                    TetCountdownActivity.class
            );

            startActivity(intent);
        });

        // Mo man hinh tra cuu ngay le
        cardHoliday.setOnClickListener(v -> {

            Intent intent = new Intent(
                    requireContext(),
                    HolidayActivity.class
            );

            startActivity(intent);
        });
        // Bat tat nhac ngay ram
        switchFullMoon.setOnCheckedChangeListener(
                (buttonView, isChecked) -> {

                    settingsManager.setFullMoonEnabled(isChecked);

                    String message = isChecked
                            ? "Đã lưu cài đặt bật nhắc ngày rằm"
                            : "Đã lưu cài đặt tắt nhắc ngày rằm";

                    Toast.makeText(
                            requireContext(),
                            message,
                            Toast.LENGTH_SHORT
                    ).show();
                }
        );

        // Bat tat nhac ngay mung 1
        switchFirstDay.setOnCheckedChangeListener(
                (buttonView, isChecked) -> {

                    settingsManager.setFirstDayEnabled(isChecked);

                    String message = isChecked
                            ? "Đã lưu cài đặt bật nhắc ngày mùng 1"
                            : "Đã lưu cài đặt tắt nhắc ngày mùng 1";

                    Toast.makeText(
                            requireContext(),
                            message,
                            Toast.LENGTH_SHORT
                    ).show();
                }
        );
    }
}