package com.lichvannien.utilities;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.lichvannien.R;

public class TetCountdownActivity extends AppCompatActivity {

    private ImageButton btnBack;

    private TextView tvTetYear;
    private TextView tvCanChiYear;
    private TextView tvDaysRemaining;
    private TextView tvCountdownMessage;
    private TextView tvTetSolarDate;

    private TextView tvInfoSolarDate;
    private TextView tvInfoLunarDate;
    private TextView tvInfoCanChi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_tet_countdown);

        initViews();
        setupListeners();
        loadTetData();
    }

    // Anh xa giao dien
    private void initViews() {
        btnBack = findViewById(R.id.btnBack);

        tvTetYear = findViewById(R.id.tvTetYear);
        tvCanChiYear = findViewById(R.id.tvCanChiYear);

        tvDaysRemaining = findViewById(R.id.tvDaysRemaining);
        tvCountdownMessage = findViewById(R.id.tvCountdownMessage);

        tvTetSolarDate = findViewById(R.id.tvTetSolarDate);

        tvInfoSolarDate = findViewById(R.id.tvInfoSolarDate);
        tvInfoLunarDate = findViewById(R.id.tvInfoLunarDate);
        tvInfoCanChi = findViewById(R.id.tvInfoCanChi);
    }

    // Tai du lieu dem nguoc Tet
    private void loadTetData() {
        try {
            TetCountdownUtils.TetInfo info = TetCountdownUtils.getTetCountdown();
            if (info != null) {
                tvDaysRemaining.setText(String.valueOf(info.daysRemaining));
                tvTetSolarDate.setText(info.tetSolarDateStr);
                tvInfoSolarDate.setText("Dương lịch: " + info.tetSolarDateStr);
                tvInfoLunarDate.setText("Âm lịch: 01/01");
                tvInfoCanChi.setText("Năm âm lịch: Tết Nguyên Đán");
            }
        } catch (Exception e) {
            tvDaysRemaining.setText("--");
            tvTetSolarDate.setText("--/--/----");
        }
    }

    // Xu ly su kien
    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
    }
}
