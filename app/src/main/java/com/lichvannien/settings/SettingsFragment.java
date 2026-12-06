
package com.lichvannien.settings;

import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.lichvannien.R;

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

    private void loadSettings() {

        switchDarkMode.setChecked(
                settingsManager.isDarkMode()
        );

        switchNotifications.setChecked(
                settingsManager.isNotificationEnabled()
        );

        updateReminderTime();
    }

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

        // CN23 - Bat/tat thong bao
        switchNotifications.setOnCheckedChangeListener(
                (buttonView, isChecked) -> {

                    settingsManager.setNotificationEnabled(
                            isChecked
                    );
                }
        );

        // CN24 - Chon gio nhac nho
        tvReminderTime.setOnClickListener(
                v -> showTimePicker()
        );
    }

    private void showTimePicker() {

        int hour = settingsManager.getReminderHour();
        int minute = settingsManager.getReminderMinute();

        TimePickerDialog dialog = new TimePickerDialog(
                requireContext(),
                (view, selectedHour, selectedMinute) -> {

                    settingsManager.setReminderTime(
                            selectedHour,
                            selectedMinute
                    );

                    updateReminderTime();
                },
                hour,
                minute,
                true
        );

        dialog.setTitle("Chọn giờ nhắc nhở");
        dialog.show();
    }

    private void updateReminderTime() {

        String time = String.format(
                Locale.getDefault(),
                "%02d:%02d",
                settingsManager.getReminderHour(),
                settingsManager.getReminderMinute()
        );

        tvReminderTime.setText(time);
    }
}
