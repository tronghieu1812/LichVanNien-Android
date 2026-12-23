package com.lichvannien.events;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.lichvannien.R;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class DailyNoteActivity extends AppCompatActivity {

    private TextView tvSelectedDate;
    private EditText etNoteContent;
    private Button btnSaveNote;
    private DatabaseHelper dbHelper;
    private String currentDate;
    private Calendar calendar = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_daily_note);

        dbHelper = new DatabaseHelper(this);

        tvSelectedDate = findViewById(R.id.tvSelectedDate);
        etNoteContent = findViewById(R.id.etNoteContent);
        btnSaveNote = findViewById(R.id.btnSaveNote);

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        currentDate = sdf.format(calendar.getTime());
        tvSelectedDate.setText("Ngày: " + currentDate);

        loadNoteForDate(currentDate);

        tvSelectedDate.setOnClickListener(v -> showDatePicker());

        btnSaveNote.setOnClickListener(v -> {
            String content = etNoteContent.getText().toString().trim();
            SimpleDateFormat timeSdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            String updatedTime = timeSdf.format(Calendar.getInstance().getTime());

            dbHelper.saveNote(currentDate, content, updatedTime);
            Toast.makeText(this, R.string.note_saved, Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void showDatePicker() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(Calendar.YEAR, year);
                    calendar.set(Calendar.MONTH, month);
                    calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                    currentDate = sdf.format(calendar.getTime());
                    tvSelectedDate.setText("Ngày: " + currentDate);
                    loadNoteForDate(currentDate);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private void loadNoteForDate(String date) {
        String content = dbHelper.getNoteByDate(date);
        etNoteContent.setText(content);
    }
}
