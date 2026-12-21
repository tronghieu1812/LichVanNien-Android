
package com.lichvannien;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.lichvannien.calendar.fragment.DayCalendarFragment;
import com.lichvannien.events.EventListActivity;
import com.lichvannien.notification.NotificationHelper;
import com.lichvannien.notification.LunarReminderScheduler;
import com.lichvannien.settings.SettingsFragment;
import com.lichvannien.settings.SettingsManager;
import com.lichvannien.utilities.UtilitiesFragment;

public class MainActivity extends AppCompatActivity {

    private SettingsManager settingsManager;
    private BottomNavigationView bottomNavigation;

    // Xu ly ket qua xin quyen thong bao
    private final ActivityResultLauncher<String>
            notificationPermissionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestPermission(),
                    isGranted -> {

                        if (isGranted) {

                            LunarReminderScheduler.scheduleAll(this);

                            Toast.makeText(
                                    this,
                                    "Đã cấp quyền thông báo",
                                    Toast.LENGTH_SHORT
                            ).show();

                        } else {

                            Toast.makeText(
                                    this,
                                    "Chưa cấp quyền thông báo",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }
            );

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        settingsManager = new SettingsManager(this);

        // Khoi phuc che do sang/toi
        AppCompatDelegate.setDefaultNightMode(
                settingsManager.isDarkMode()
                        ? AppCompatDelegate.MODE_NIGHT_YES
                        : AppCompatDelegate.MODE_NIGHT_NO
        );

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNavigation = findViewById(R.id.bottomNavigation);

        // Khoi tao kenh thong bao
        NotificationHelper.createNotificationChannel(this);

        // Xu ly thanh dieu huong
        bottomNavigation.setOnItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.nav_calendar) {

                showCalendar();
                return true;

            } else if (id == R.id.nav_events) {

                startActivity(new Intent(
                        this,
                        EventListActivity.class
                ));

                return false;

            } else if (id == R.id.nav_utilities) {

                showUtilities();
                return true;

            } else if (id == R.id.nav_settings) {

                showSettings();
                return true;
            }

            return false;
        });

        // Man hinh mac dinh khi mo ung dung
        if (savedInstanceState == null) {

            bottomNavigation.setSelectedItemId(R.id.nav_calendar);

            if (getSupportFragmentManager()
                    .findFragmentById(R.id.fragmentContainer) == null) {

                showCalendar();
            }

            // Xin quyen thong bao
            requestNotificationPermission();
        }

        // Khoi phuc cac lich nhac am lich
        LunarReminderScheduler.scheduleAll(this);
    }

    // Xin quyen thong bao tren Android 13 tro len
    private void requestNotificationPermission() {

        if (!settingsManager.isNotificationEnabled()) {
            return;
        }

        if (Build.VERSION.SDK_INT >= 33) {

            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED) {

                // Chi tu dong hoi quyen mot lan
                boolean alreadyRequested =
                        getSharedPreferences(
                                "notification_permissions",
                                MODE_PRIVATE
                        ).getBoolean(
                                "permission_requested",
                                false
                        );

                if (!alreadyRequested) {

                    getSharedPreferences(
                            "notification_permissions",
                            MODE_PRIVATE
                    ).edit()
                            .putBoolean(
                                    "permission_requested",
                                    true
                            )
                            .apply();

                    notificationPermissionLauncher.launch(
                            Manifest.permission.POST_NOTIFICATIONS
                    );
                }
            }
        }
    }

    // Hien thi Fragment trong khung noi dung
    private void showFragment(Fragment fragment) {

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }

    // Hien thi man hinh Lich cua TV1
    private void showCalendar() {

        showFragment(new DayCalendarFragment());
    }

    // Hien thi man hinh Tien ich
    private void showUtilities() {

        showFragment(new UtilitiesFragment());
    }

    // Hien thi man hinh Cai dat
    private void showSettings() {

        showFragment(new SettingsFragment());
    }
}
