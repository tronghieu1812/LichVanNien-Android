
package com.lichvannien;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.lichvannien.calendar.fragment.DayCalendarFragment;
import com.lichvannien.events.EventListActivity;
import com.lichvannien.settings.SettingsFragment;
import com.lichvannien.settings.SettingsManager;
import com.lichvannien.utilities.UtilitiesFragment;

public class MainActivity extends AppCompatActivity {

    private SettingsManager settingsManager;
    private BottomNavigationView bottomNavigation;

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
