package com.lichvannien;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.lichvannien.events.EventListActivity;
import com.lichvannien.settings.SettingsFragment;
import com.lichvannien.settings.SettingsManager;

public class MainActivity extends AppCompatActivity {

    private SettingsManager settingsManager;
    private BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        settingsManager = new SettingsManager(this);

        AppCompatDelegate.setDefaultNightMode(
                settingsManager.isDarkMode()
                        ? AppCompatDelegate.MODE_NIGHT_YES
                        : AppCompatDelegate.MODE_NIGHT_NO
        );

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNavigation = findViewById(R.id.bottomNavigation);

        bottomNavigation.setOnItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.nav_calendar) {

                Toast.makeText(this,
                        "Module Lịch đang phát triển",
                        Toast.LENGTH_SHORT).show();

                return false;

            } else if (id == R.id.nav_events) {

                startActivity(new Intent(
                        this,
                        EventListActivity.class
                ));

                return false;

            } else if (id == R.id.nav_utilities) {

                Toast.makeText(this,
                        "Module Tiện ích đang phát triển",
                        Toast.LENGTH_SHORT).show();

                return false;

            } else if (id == R.id.nav_settings) {

                showSettings();
                return true;
            }

            return false;
        });

        if (savedInstanceState == null) {
            bottomNavigation.setSelectedItemId(R.id.nav_settings);
        }
    }

    private void showSettings() {

        getSupportFragmentManager()
                .beginTransaction()
                .replace(
                        R.id.fragmentContainer,
                        new SettingsFragment()
                )
                .commit();
    }
}