package com.lichvannien.events;

import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Switch;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.lichvannien.R;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AddEditEventActivity extends AppCompatActivity {

    private EditText etTitle, etDesc, etDate, etTime;
    private Switch switchReminder;
    private RadioGroup rgColors;
    private Button btnSave, btnCancel;

    private DatabaseHelper dbHelper;
    private EventModel editingEvent = null;
    private String selectedColor = "#2563EB"; // Default primary blue
    private Calendar calendar = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_event);

        dbHelper = new DatabaseHelper(this);

        etTitle = findViewById(R.id.etEventTitle);
        etDesc = findViewById(R.id.etEventDesc);
        etDate = findViewById(R.id.etEventDate);
        etTime = findViewById(R.id.etEventTime);
        switchReminder = findViewById(R.id.switchReminder);
        rgColors = findViewById(R.id.rgColors);
        btnSave = findViewById(R.id.btnSaveEvent);
        btnCancel = findViewById(R.id.btnCancelEvent);

        // Check if editing existing event
        if (getIntent().hasExtra("event_object")) {
            editingEvent = (EventModel) getIntent().getSerializableExtra("event_object");
            if (editingEvent != null) {
                etTitle.setText(editingEvent.getTitle());
                etDesc.setText(editingEvent.getDescription());
                etDate.setText(editingEvent.getEventDate());
                etTime.setText(editingEvent.getEventTime());
                switchReminder.setChecked(editingEvent.isReminder());
                selectedColor = editingEvent.getColor();
            }
        } else {
            // Default date today
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            etDate.setText(sdf.format(calendar.getTime()));
        }

        etDate.setOnClickListener(v -> showDatePicker());
        etTime.setOnClickListener(v -> showTimePicker());

        rgColors.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbBlue) selectedColor = "#2563EB";
            else if (checkedId == R.id.rbRed) selectedColor = "#DC2626";
            else if (checkedId == R.id.rbGreen) selectedColor = "#16A34A";
            else if (checkedId == R.id.rbOrange) selectedColor = "#D97706";
            else if (checkedId == R.id.rbPurple) selectedColor = "#7C3AED";
        });

        btnSave.setOnClickListener(v -> saveEvent());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void showDatePicker() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(Calendar.YEAR, year);
                    calendar.set(Calendar.MONTH, month);
                    calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                    etDate.setText(sdf.format(calendar.getTime()));
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private void showTimePicker() {
        TimePickerDialog timePickerDialog = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    String timeStr = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute);
                    etTime.setText(timeStr);
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true
        );
        timePickerDialog.show();
    }

    private void saveEvent() {
        String title = etTitle.getText().toString().trim();
        String desc = etDesc.getText().toString().trim();
        String date = etDate.getText().toString().trim();
        String time = etTime.getText().toString().trim();
        boolean isReminder = switchReminder.isChecked();

        if (title.isEmpty()) {
            etTitle.setError("Vui lòng nhập tiêu đề sự kiện");
            return;
        }

        if (date.isEmpty()) {
            etDate.setError("Vui lòng chọn ngày diễn ra");
            return;
        }

        if (editingEvent == null) {
            EventModel newEvent = new EventModel(title, desc, date, time, selectedColor, isReminder, date + " " + (time.isEmpty() ? "08:00" : time));
            long id = dbHelper.insertEvent(newEvent);
            if (id != -1 && isReminder) {
                scheduleAlarm(newEvent);
            }
            Toast.makeText(this, R.string.event_saved, Toast.LENGTH_SHORT).show();
        } else {
            editingEvent.setTitle(title);
            editingEvent.setDescription(desc);
            editingEvent.setEventDate(date);
            editingEvent.setEventTime(time);
            editingEvent.setColor(selectedColor);
            editingEvent.setReminder(isReminder);
            editingEvent.setReminderTime(date + " " + (time.isEmpty() ? "08:00" : time));
            dbHelper.updateEvent(editingEvent);
            if (isReminder) {
                scheduleAlarm(editingEvent);
            }
            Toast.makeText(this, R.string.event_saved, Toast.LENGTH_SHORT).show();
        }

        finish();
    }

    private void scheduleAlarm(EventModel event) {
        // Simple alarm scheduling logic
        Intent intent = new Intent(this, AlarmReceiver.class);
        intent.putExtra("event_title", event.getTitle());
        intent.putExtra("event_desc", event.getDescription());

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                (int) event.getId(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        // For demonstration / implementation simplicity
    }
}
