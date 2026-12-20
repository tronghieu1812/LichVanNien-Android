
package com.lichvannien.settings;

import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.lichvannien.R;
import com.lichvannien.events.EventReminderScheduler;
import com.lichvannien.notification.LunarReminderScheduler;
import com.lichvannien.notification.NotificationHelper;

import java.util.Locale;

public class SettingsFragment extends Fragment {

    private SettingsManager settingsManager;

    private CompoundButton switchDarkMode;
    private CompoundButton switchNotifications;
    private TextView tvReminderTime;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        return inflater.inflate(
                R.layout.fragment_settings,
                container,
                false
        );
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        settingsManager = new SettingsManager(requireContext());

        switchDarkMode = view.findViewById(R.id.switchDarkMode);
        switchNotifications = view.findViewById(R.id.switchNotifications);
        tvReminderTime = view.findViewById(R.id.tvReminderTime);

        loadSettings();
        setupListeners();
    }

    // Doc cac cai dat da luu
    private void loadSettings() {

        switchDarkMode.setChecked(
                settingsManager.isDarkMode()
        );

        switchNotifications.setChecked(
                settingsManager.isNotificationEnabled()
        );

        updateReminderTime();
    }

    // Xu ly su kien giao dien
    private void setupListeners() {

        // CN22 - Bat/tat che do toi
        switchDarkMode.setOnCheckedChangeListener(
                (buttonView, isChecked) -> {

                    settingsManager.setDarkMode(isChecked);

                    AppCompatDelegate.setDefaultNightMode(
                            isChecked
                                    ? AppCompatDelegate.MODE_NIGHT_YES
                                    : AppCompatDelegate.MODE_NIGHT_NO
                    );
                }
        );

        // CN23 - Bat/tat thong bao chung
        switchNotifications.setOnCheckedChangeListener(
                (buttonView, isChecked) -> {

                    settingsManager.setNotificationEnabled(
                            isChecked
                    );

                    if (isChecked) {

                        // Khoi phuc lich nhac am lich
                        LunarReminderScheduler.scheduleAll(
                                requireContext()
                        );

                        // Khoi phuc lich nhac su kien
                        EventReminderScheduler.scheduleAll(
                                requireContext()
                        );

                        // Kiem tra quyen thong bao
                        if (NotificationHelper.hasNotificationPermission(
                                requireContext())) {

                            showToast(
                                    "Đã bật thông báo"
                            );

                        } else {

                            showToast(
                                    "Hãy cấp quyền thông báo trong cài đặt điện thoại"
                            );
                        }

                    } else {

                        // Huy tat ca lich nhac am lich
                        LunarReminderScheduler.cancelAll(
                                requireContext()
                        );

                        // Huy tat ca lich nhac su kien
                        EventReminderScheduler.cancelAll(
                                requireContext()
                        );

                        // Xoa thong bao ngay ram
                        NotificationHelper.cancelNotification(
                                requireContext(),
                                NotificationHelper.FULL_MOON_NOTIFICATION_ID
                        );

                        // Xoa thong bao ngay mung 1
                        NotificationHelper.cancelNotification(
                                requireContext(),
                                NotificationHelper.FIRST_DAY_NOTIFICATION_ID
                        );

                        showToast(
                                "Đã tắt thông báo chung"
                        );
                    }
                }
        );

        // CN24 - Chon gio nhac nho
        tvReminderTime.setOnClickListener(
                v -> showTimePicker()
        );
    }

    // Hien thi hop thoai chon gio
    private void showTimePicker() {

        int hour = settingsManager.getReminderHour();
        int minute = settingsManager.getReminderMinute();

        TimePickerDialog dialog = new TimePickerDialog(
                requireContext(),
                (view, selectedHour, selectedMinute) -> {

                    // Luu gio nhac moi
                    settingsManager.setReminderTime(
                            selectedHour,
                            selectedMinute
                    );

                    // Cap nhat giao dien
                    updateReminderTime();

                    // Chi cap nhat lich nhac am lich
                    LunarReminderScheduler.scheduleAll(
                            requireContext()
                    );

                    if (!settingsManager.isNotificationEnabled()) {

                        showToast(
                                "Đã lưu giờ nhắc. Thông báo chung đang tắt."
                        );

                    } else if (!NotificationHelper.hasNotificationPermission(
                            requireContext())) {

                        showToast(
                                "Đã lưu giờ nhắc. Chưa có quyền thông báo."
                        );

                    } else {

                        showToast(
                                "Đã cập nhật giờ nhắc nhở"
                        );
                    }
                },
                hour,
                minute,
                true
        );

        dialog.setTitle("Chọn giờ nhắc nhở");
        dialog.show();
    }

    // Hien thi gio nhac da luu
    private void updateReminderTime() {

        String time = String.format(
                Locale.getDefault(),
                "%02d:%02d",
                settingsManager.getReminderHour(),
                settingsManager.getReminderMinute()
        );

        tvReminderTime.setText(time);
    }

    // Hien thi thong bao ngan
    private void showToast(String message) {

        Toast.makeText(
                requireContext(),
                message,
                Toast.LENGTH_SHORT
        ).show();
    }
}
