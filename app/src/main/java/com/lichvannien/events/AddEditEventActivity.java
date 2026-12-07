
package com.lichvannien.events;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Switch;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.lichvannien.R;
import com.lichvannien.settings.SettingsManager;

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

    private String selectedColor = "#2563EB";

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

        // Kiem tra che do chinh sua su kien
        if (getIntent().hasExtra("event_object")) {

            editingEvent = (EventModel) getIntent()
                    .getSerializableExtra("event_object");

            if (editingEvent != null) {

                etTitle.setText(editingEvent.getTitle());

                etDesc.setText(editingEvent.getDescription());

                etDate.setText(editingEvent.getEventDate());

                etTime.setText(editingEvent.getEventTime());

                switchReminder.setChecked(
                        editingEvent.isReminder()
                );

                selectedColor = editingEvent.getColor();
            }

        } else {

            SimpleDateFormat sdf =
                    new SimpleDateFormat(
                            "yyyy-MM-dd",
                            Locale.getDefault()
                    );

            etDate.setText(sdf.format(calendar.getTime()));
        }

        etDate.setOnClickListener(v -> showDatePicker());

        etTime.setOnClickListener(v -> showTimePicker());

        rgColors.setOnCheckedChangeListener(
                (group, checkedId) -> {

                    if (checkedId == R.id.rbBlue) {

                        selectedColor = "#2563EB";

                    } else if (checkedId == R.id.rbRed) {

                        selectedColor = "#DC2626";

                    } else if (checkedId == R.id.rbGreen) {

                        selectedColor = "#16A34A";

                    } else if (checkedId == R.id.rbOrange) {

                        selectedColor = "#D97706";

                    } else if (checkedId == R.id.rbPurple) {

                        selectedColor = "#7C3AED";
                    }
                }
        );

        btnSave.setOnClickListener(v -> saveEvent());

        btnCancel.setOnClickListener(v -> finish());
    }

    // Chon ngay su kien
    private void showDatePicker() {

        DatePickerDialog datePickerDialog =
                new DatePickerDialog(
                        this,

                        (view, year, month, dayOfMonth) -> {

                            calendar.set(
                                    year,
                                    month,
                                    dayOfMonth
                            );

                            SimpleDateFormat sdf =
                                    new SimpleDateFormat(
                                            "yyyy-MM-dd",
                                            Locale.getDefault()
                                    );

                            etDate.setText(
                                    sdf.format(calendar.getTime())
                            );
                        },

                        calendar.get(Calendar.YEAR),

                        calendar.get(Calendar.MONTH),

                        calendar.get(Calendar.DAY_OF_MONTH)
                );

        datePickerDialog.show();
    }

    // Chon gio su kien
    private void showTimePicker() {

        TimePickerDialog timePickerDialog =
                new TimePickerDialog(
                        this,

                        (view, hourOfDay, minute) -> {

                            String timeStr =
                                    String.format(
                                            Locale.US,
                                            "%02d:%02d",
                                            hourOfDay,
                                            minute
                                    );

                            etTime.setText(timeStr);
                        },

                        calendar.get(Calendar.HOUR_OF_DAY),

                        calendar.get(Calendar.MINUTE),

                        true
                );

        timePickerDialog.show();
    }

    // Luu su kien
    private void saveEvent() {

        String title =
                etTitle.getText().toString().trim();

        String desc =
                etDesc.getText().toString().trim();

        String date =
                etDate.getText().toString().trim();

        String time =
                etTime.getText().toString().trim();

        boolean isReminder =
                switchReminder.isChecked();

        // Kiem tra du lieu bat buoc
        if (title.isEmpty()) {

            etTitle.setError(
                    "Vui lòng nhập tiêu đề sự kiện"
            );

            return;
        }

        if (date.isEmpty()) {

            etDate.setError(
                    "Vui lòng chọn ngày diễn ra"
            );

            return;
        }

        // Mac dinh nhac luc 08:00 neu chua chon gio
        String reminderTime =
                date + " "
                        + (time.isEmpty() ? "08:00" : time);

        // ========================================
        // THEM SU KIEN MOI
        // ========================================

        if (editingEvent == null) {

            EventModel newEvent =
                    new EventModel(
                            title,
                            desc,
                            date,
                            time,
                            selectedColor,
                            isReminder,
                            reminderTime
                    );

            long id = dbHelper.insertEvent(newEvent);

            // Kiem tra ket qua luu database
            if (id == -1) {

                Toast.makeText(
                        this,
                        "Không thể lưu sự kiện",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            // Gan ID do SQLite tao
            newEvent.setId(id);

            // Dat lich neu duoc phep
            EventReminderScheduler.schedule(
                    this,
                    newEvent
            );

            // ========================================
            // CAP NHAT SU KIEN
            // ========================================

        } else {

            editingEvent.setTitle(title);

            editingEvent.setDescription(desc);

            editingEvent.setEventDate(date);

            editingEvent.setEventTime(time);

            editingEvent.setColor(selectedColor);

            editingEvent.setReminder(isReminder);

            editingEvent.setReminderTime(reminderTime);

            int rows = dbHelper.updateEvent(editingEvent);

            if (rows <= 0) {

                Toast.makeText(
                        this,
                        "Không thể cập nhật sự kiện",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            // Scheduler tu huy lich cu
            // Va dat lich moi neu du dieu kien
            EventReminderScheduler.schedule(
                    this,
                    editingEvent
            );
        }

        // Kiem tra thong bao chung
        SettingsManager settingsManager =
                new SettingsManager(this);

        if (isReminder
                && !settingsManager.isNotificationEnabled()) {

            Toast.makeText(
                    this,
                    "Đã lưu sự kiện. Thông báo chung đang tắt.",
                    Toast.LENGTH_LONG
            ).show();

        } else {

            Toast.makeText(
                    this,
                    R.string.event_saved,
                    Toast.LENGTH_SHORT
            ).show();
        }

        finish();
    }
}
