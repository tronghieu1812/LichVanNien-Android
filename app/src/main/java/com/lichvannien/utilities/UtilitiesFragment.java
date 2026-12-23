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
import com.lichvannien.notification.LunarReminderScheduler;
import com.lichvannien.notification.NotificationHelper;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

public class UtilitiesFragment extends Fragment {

    private SettingsManager settingsManager;

    private MaterialCardView cardTetCountdown;
    private MaterialCardView cardHoliday;

    // Bo sung tu develop
    private MaterialCardView cardFullMoon;
    private MaterialCardView cardFirstDay;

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

        // Cap nhat du lieu khi quay lai man hinh
        loadTetCountdown();
        loadLunarReminderDates();
    }

    // Anh xa cac thanh phan giao dien
    private void initViews(View view) {

        cardTetCountdown = view.findViewById(R.id.cardTetCountdown);
        cardHoliday = view.findViewById(R.id.cardHoliday);

        // Bo sung tu develop
        cardFullMoon = view.findViewById(R.id.cardFullMoon);
        cardFirstDay = view.findViewById(R.id.cardFirstDay);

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

            int[] today = TetCountdownUtils.getToday();

            int[] tetDate = TetCountdownUtils.getNextTetDate(
                    today[0],
                    today[1],
                    today[2]
            );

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

            int daysRemaining = tetJulian - todayJulian;

            String formattedDate = String.format(
                    Locale.US,
                    "%02d/%02d/%04d",
                    tetDate[0],
                    tetDate[1],
                    tetDate[2]
            );

            tvCountdownDays.setText(
                    daysRemaining + " ngày"
            );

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

    // Hien thi ngay ram va mung 1 tiep theo
    private void loadLunarReminderDates() {

        SimpleDateFormat formatter =
                new SimpleDateFormat(
                        "dd/MM/yyyy",
                        Locale.US
                );

        formatter.setTimeZone(
                TimeZone.getTimeZone("Asia/Ho_Chi_Minh")
        );

        // Tim ngay ram tiep theo
        try {

            Calendar nextFullMoon =
                    LunarReminderUtils.getNextFullMoon();

            tvNextFullMoon.setText(
                    "Ngày rằm: "
                            + formatter.format(
                            nextFullMoon.getTime()
                    )
            );

        } catch (IllegalArgumentException |
                 IllegalStateException e) {

            tvNextFullMoon.setText(
                    "Không xác định được ngày rằm"
            );
        }

        // Tim ngay mung 1 tiep theo
        try {

            Calendar nextFirstDay =
                    LunarReminderUtils.getNextFirstDay();

            tvNextFirstDay.setText(
                    "Mùng 1: "
                            + formatter.format(
                            nextFirstDay.getTime()
                    )
            );

        } catch (IllegalArgumentException |
                 IllegalStateException e) {

            tvNextFirstDay.setText(
                    "Không xác định được ngày mùng 1"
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

        // Bo sung tu develop:
        // Click ca the de bat/tat nhac ngay ram
        if (cardFullMoon != null) {
            cardFullMoon.setOnClickListener(
                    v -> switchFullMoon.toggle()
            );
        }

        // Click ca the de bat/tat nhac ngay mung 1
        if (cardFirstDay != null) {
            cardFirstDay.setOnClickListener(
                    v -> switchFirstDay.toggle()
            );
        }

        // Bat tat nhac ngay ram
        switchFullMoon.setOnCheckedChangeListener(
                (buttonView, isChecked) -> {

                    settingsManager.setFullMoonEnabled(isChecked);

                    if (isChecked) {

                        // Dat lich nhac ngay ram
                        LunarReminderScheduler.scheduleFullMoon(
                                requireContext()
                        );

                        showReminderStatus("ngày rằm");

                    } else {

                        // Huy lich nhac ngay ram
                        LunarReminderScheduler.cancelFullMoon(
                                requireContext()
                        );

                        // Xoa thong bao dang hien thi
                        NotificationHelper.cancelNotification(
                                requireContext(),
                                NotificationHelper.FULL_MOON_NOTIFICATION_ID
                        );

                        Toast.makeText(
                                requireContext(),
                                "Đã tắt nhắc ngày rằm",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );

        // Bat tat nhac ngay mung 1
        switchFirstDay.setOnCheckedChangeListener(
                (buttonView, isChecked) -> {

                    settingsManager.setFirstDayEnabled(isChecked);

                    if (isChecked) {

                        // Dat lich nhac ngay mung 1
                        LunarReminderScheduler.scheduleFirstDay(
                                requireContext()
                        );

                        showReminderStatus("ngày mùng 1");

                    } else {

                        // Huy lich nhac ngay mung 1
                        LunarReminderScheduler.cancelFirstDay(
                                requireContext()
                        );

                        // Xoa thong bao dang hien thi
                        NotificationHelper.cancelNotification(
                                requireContext(),
                                NotificationHelper.FIRST_DAY_NOTIFICATION_ID
                        );

                        Toast.makeText(
                                requireContext(),
                                "Đã tắt nhắc ngày mùng 1",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );
    }

    // Hien thi trang thai nhac nho
    private void showReminderStatus(String reminderName) {

        String message;

        if (!settingsManager.isNotificationEnabled()) {

            message = "Đã lưu cài đặt. Thông báo chung đang tắt.";

        } else if (!NotificationHelper.hasNotificationPermission(
                requireContext())) {

            message = "Đã lưu cài đặt. Chưa có quyền thông báo.";

        } else {

            message = "Đã bật nhắc " + reminderName;
        }

        Toast.makeText(
                requireContext(),
                message,
                Toast.LENGTH_SHORT
        ).show();
    }
}