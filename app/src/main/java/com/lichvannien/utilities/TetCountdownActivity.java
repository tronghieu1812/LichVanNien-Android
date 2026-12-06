
package com.lichvannien.utilities;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.lichvannien.R;
import com.lichvannien.calendar.utils.CanChiUtils;
import com.lichvannien.calendar.utils.SolarCalendarUtils;

import java.util.Locale;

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
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Cap nhat du lieu khi mo man hinh
        loadTetCountdown();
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

    // Xu ly su kien
    private void setupListeners() {

        btnBack.setOnClickListener(v -> finish());
    }

    // Tinh toan va hien thi thong tin Tet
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

            int tetDay = tetDate[0];
            int tetMonth = tetDate[1];
            int tetYear = tetDate[2];

            // Tinh so ngay con lai
            int todayJulian = SolarCalendarUtils.toJulianDay(
                    today[0], today[1], today[2]
            );

            int tetJulian = SolarCalendarUtils.toJulianDay(
                    tetDay, tetMonth, tetYear
            );

            int daysRemaining = tetJulian - todayJulian;

            // Lay Can Chi cua nam Tet
            String canChi = CanChiUtils.getYearCanChi(tetYear);

            // Lay thu trong tuan
            String weekday = SolarCalendarUtils.getDayOfWeek(
                    tetDay, tetMonth, tetYear
            );

            // Dinh dang ngay duong lich
            String solarDate = String.format(
                    Locale.US,
                    "%02d/%02d/%04d",
                    tetDay,
                    tetMonth,
                    tetYear
            );

            // Dinh dang ngay am lich
            String lunarDate = String.format(
                    Locale.US,
                    "01/01/%04d",
                    tetYear
            );

            // Hien thi thong tin chinh
            tvTetYear.setText("Tết Nguyên đán " + tetYear);

            tvCanChiYear.setText("Năm " + canChi);

            tvDaysRemaining.setText(
                    String.valueOf(daysRemaining)
            );

            tvTetSolarDate.setText(
                    weekday + ", " + solarDate
            );

            // Hien thi thong bao vao ngay Tet
            if (daysRemaining == 0) {

                tvCountdownMessage.setText(
                        "Chúc mừng năm mới!"
                );

            } else {

                tvCountdownMessage.setText(
                        "Ngày còn lại đến Tết"
                );
            }

            // Hien thi thong tin chi tiet
            tvInfoSolarDate.setText(
                    "Dương lịch: " + solarDate
            );

            tvInfoLunarDate.setText(
                    "Âm lịch: " + lunarDate
            );

            tvInfoCanChi.setText(
                    "Năm âm lịch: " + canChi
            );

        } catch (IllegalArgumentException e) {

            // Xu ly ngay ngoai pham vi ho tro
            tvTetYear.setText("Tết Nguyên đán");
            tvCanChiYear.setText("--");
            tvDaysRemaining.setText("--");

            tvCountdownMessage.setText(
                    "Ngày ngoài phạm vi hỗ trợ"
            );

            tvTetSolarDate.setText("--");
            tvInfoSolarDate.setText("Dương lịch: --");
            tvInfoLunarDate.setText("Âm lịch: --");
            tvInfoCanChi.setText("Năm âm lịch: --");
        }
    }
}
