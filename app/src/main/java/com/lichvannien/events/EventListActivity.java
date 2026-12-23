
package com.lichvannien.events;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.lichvannien.R;

import java.util.List;

public class EventListActivity extends AppCompatActivity
        implements EventAdapter.OnEventClickListener {

    private DatabaseHelper dbHelper;
    private RecyclerView recyclerView;
    private EventAdapter eventAdapter;
    private EditText etSearch;
    private FloatingActionButton fabAdd, fabNote;
    private List<EventModel> eventList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_event_list);

        dbHelper = new DatabaseHelper(this);

        recyclerView = findViewById(R.id.recyclerViewEvents);
        etSearch = findViewById(R.id.etSearchEvents);
        fabAdd = findViewById(R.id.fabAddEvent);
        fabNote = findViewById(R.id.fabDailyNote);

        recyclerView.setLayoutManager(
                new LinearLayoutManager(this)
        );

        loadEvents();

        // Tim kiem su kien
        etSearch.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s,
                    int start,
                    int count,
                    int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s,
                    int start,
                    int before,
                    int count) {

                filterEvents(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        // Them su kien
        fabAdd.setOnClickListener(v -> {

            Intent intent = new Intent(
                    EventListActivity.this,
                    AddEditEventActivity.class
            );

            startActivity(intent);
        });

        // Ghi chu theo ngay
        fabNote.setOnClickListener(v -> {

            Intent intent = new Intent(
                    EventListActivity.this,
                    DailyNoteActivity.class
            );

            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {

        super.onResume();

        loadEvents();
    }

    // Tai danh sach su kien
    private void loadEvents() {

        eventList = dbHelper.getAllEvents();

        if (eventAdapter == null) {

            eventAdapter = new EventAdapter(
                    eventList,
                    this
            );

            recyclerView.setAdapter(eventAdapter);

        } else {

            eventAdapter.updateData(eventList);
        }
    }

    // Tim kiem su kien
    private void filterEvents(String keyword) {

        if (keyword.isEmpty()) {

            loadEvents();

        } else {

            List<EventModel> filtered =
                    dbHelper.searchEvents(keyword);

            eventAdapter.updateData(filtered);
        }
    }

    // Chinh sua su kien
    @Override
    public void onEventClick(EventModel event) {

        Intent intent = new Intent(
                EventListActivity.this,
                AddEditEventActivity.class
        );

        intent.putExtra("event_object", event);

        startActivity(intent);
    }

    // Xoa su kien va huy lich nhac
    @Override
    public void onDeleteClick(EventModel event) {

        new AlertDialog.Builder(this)

                .setTitle(R.string.delete)

                .setMessage(R.string.confirm_delete)

                .setPositiveButton(
                        R.string.delete,
                        (dialog, which) -> {

                            // Xoa su kien trong SQLite
                            dbHelper.deleteEvent(event.getId());

                            // Huy lich nhac tuong ung
                            EventReminderScheduler.cancel(
                                    EventListActivity.this,
                                    event.getId()
                            );

                            // Cap nhat danh sach
                            loadEvents();
                        }
                )

                .setNegativeButton(
                        R.string.cancel,
                        null
                )

                .show();
    }
}
