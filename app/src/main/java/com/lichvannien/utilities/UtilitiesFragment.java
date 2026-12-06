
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
import com.lichvannien.calendar.utils.SolarCalendarUtils;
import com.lichvannien.settings.SettingsManager;

import java.util.Locale;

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

    @Override
    public void onResume() {
        super.onResume();

        // Cap nhat dem nguoc khi quay lai man hinh
        loadTetCountdown();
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

    // Tinh va hien thi so ngay con lai den Tet
    private void loadTetCountdown() {

        try {

            // Lay ngay hien tai
            int[] today = TetCountdownUtils.getToday();

            // Tim ngay Tet gan nhat chua qua
            int[] tetDate = TetCountdownUtils.getNextTetDate(
                    today[0],
                    today[1],
                    today[2]
            );

            // Chuyen sang so ngay Julian
            int todayJulian = SolarCalendarUtils.toJulianDay(
                    today[0],
                    today[1],
                    today[2]
            );

            int tetJulian = SolarCalendarUtils.toJulianDay(
                    tetDate[0],
                    tetDate[1],
                    tetDate[2]
            );

            // Tinh so ngay con lai
            int daysRemaining = tetJulian - todayJulian;

            // Dinh dang ngay Tet
            String formattedDate = String.format(
                    Locale.US,
                    "%02d/%02d/%04d",
                    tetDate[0],
                    tetDate[1],
                    tetDate[2]
            );

            // Hien thi so ngay con lai
            tvCountdownDays.setText(
                    daysRemaining + " ngày"
            );

            // Hien thi thong tin Tet
            if (daysRemaining == 0) {

                tvTetDate.setText(
                        "Chúc mừng năm mới!"
                );

            } else {

                tvTetDate.setText(
                        "Tết Nguyên đán: " + formattedDate
                );
            }

        } catch (IllegalArgumentException e) {

            tvCountdownDays.setText("-- ngày");

            tvTetDate.setText(
                    "Ngày ngoài phạm vi hỗ trợ"
            );
        }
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
