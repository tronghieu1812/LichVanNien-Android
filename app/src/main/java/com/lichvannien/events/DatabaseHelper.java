package com.lichvannien.events;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "lichvannien.db";
    private static final int DATABASE_VERSION = 1;

    // Table Events
    public static final String TABLE_EVENTS = "events";
    public static final String COLUMN_EVENT_ID = "id";
    public static final String COLUMN_EVENT_TITLE = "title";
    public static final String COLUMN_EVENT_DESC = "description";
    public static final String COLUMN_EVENT_DATE = "event_date";
    public static final String COLUMN_EVENT_TIME = "event_time";
    public static final String COLUMN_EVENT_COLOR = "color";
    public static final String COLUMN_EVENT_REMINDER = "is_reminder";
    public static final String COLUMN_EVENT_REMINDER_TIME = "reminder_time";

    // Table Notes
    public static final String TABLE_NOTES = "notes";
    public static final String COLUMN_NOTE_ID = "id";
    public static final String COLUMN_NOTE_DATE = "note_date";
    public static final String COLUMN_NOTE_CONTENT = "content";
    public static final String COLUMN_NOTE_UPDATED = "updated_at";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_EVENTS_TABLE = "CREATE TABLE " + TABLE_EVENTS + "("
                + COLUMN_EVENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_EVENT_TITLE + " TEXT NOT NULL,"
                + COLUMN_EVENT_DESC + " TEXT,"
                + COLUMN_EVENT_DATE + " TEXT NOT NULL,"
                + COLUMN_EVENT_TIME + " TEXT,"
                + COLUMN_EVENT_COLOR + " TEXT NOT NULL,"
                + COLUMN_EVENT_REMINDER + " INTEGER NOT NULL,"
                + COLUMN_EVENT_REMINDER_TIME + " TEXT" + ")";

        String CREATE_NOTES_TABLE = "CREATE TABLE " + TABLE_NOTES + "("
                + COLUMN_NOTE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_NOTE_DATE + " TEXT NOT NULL UNIQUE,"
                + COLUMN_NOTE_CONTENT + " TEXT NOT NULL,"
                + COLUMN_NOTE_UPDATED + " TEXT NOT NULL" + ")";

        db.execSQL(CREATE_EVENTS_TABLE);
        db.execSQL(CREATE_NOTES_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EVENTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NOTES);
        onCreate(db);
    }

    // --- EVENT OPERATIONS ---

    public long insertEvent(EventModel event) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_EVENT_TITLE, event.getTitle());
        values.put(COLUMN_EVENT_DESC, event.getDescription());
        values.put(COLUMN_EVENT_DATE, event.getEventDate());
        values.put(COLUMN_EVENT_TIME, event.getEventTime());
        values.put(COLUMN_EVENT_COLOR, event.getColor());
        values.put(COLUMN_EVENT_REMINDER, event.isReminder() ? 1 : 0);
        values.put(COLUMN_EVENT_REMINDER_TIME, event.getReminderTime());

        long id = db.insert(TABLE_EVENTS, null, values);
        db.close();
        return id;
    }

    public int updateEvent(EventModel event) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_EVENT_TITLE, event.getTitle());
        values.put(COLUMN_EVENT_DESC, event.getDescription());
        values.put(COLUMN_EVENT_DATE, event.getEventDate());
        values.put(COLUMN_EVENT_TIME, event.getEventTime());
        values.put(COLUMN_EVENT_COLOR, event.getColor());
        values.put(COLUMN_EVENT_REMINDER, event.isReminder() ? 1 : 0);
        values.put(COLUMN_EVENT_REMINDER_TIME, event.getReminderTime());

        int rows = db.update(TABLE_EVENTS, values, COLUMN_EVENT_ID + " = ?",
                new String[]{String.valueOf(event.getId())});
        db.close();
        return rows;
    }

    public void deleteEvent(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_EVENTS, COLUMN_EVENT_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    public List<EventModel> getAllEvents() {
        List<EventModel> eventList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_EVENTS + " ORDER BY " + COLUMN_EVENT_DATE + " ASC, " + COLUMN_EVENT_TIME + " ASC";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                EventModel event = new EventModel();
                event.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_EVENT_ID)));
                event.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EVENT_TITLE)));
                event.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EVENT_DESC)));
                event.setEventDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EVENT_DATE)));
                event.setEventTime(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EVENT_TIME)));
                event.setColor(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EVENT_COLOR)));
                event.setReminder(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_EVENT_REMINDER)) == 1);
                event.setReminderTime(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EVENT_REMINDER_TIME)));
                eventList.add(event);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return eventList;
    }

    public List<EventModel> searchEvents(String keyword) {
        List<EventModel> eventList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_EVENTS + " WHERE " + COLUMN_EVENT_TITLE + " LIKE ? OR " + COLUMN_EVENT_DESC + " LIKE ? ORDER BY " + COLUMN_EVENT_DATE + " ASC";
        Cursor cursor = db.rawQuery(query, new String[]{"%" + keyword + "%", "%" + keyword + "%"});

        if (cursor.moveToFirst()) {
            do {
                EventModel event = new EventModel();
                event.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_EVENT_ID)));
                event.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EVENT_TITLE)));
                event.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EVENT_DESC)));
                event.setEventDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EVENT_DATE)));
                event.setEventTime(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EVENT_TIME)));
                event.setColor(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EVENT_COLOR)));
                event.setReminder(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_EVENT_REMINDER)) == 1);
                event.setReminderTime(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EVENT_REMINDER_TIME)));
                eventList.add(event);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return eventList;
    }

    // --- NOTE OPERATIONS ---

    public void saveNote(String date, String content, String updatedTime) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NOTE_DATE, date);
        values.put(COLUMN_NOTE_CONTENT, content);
        values.put(COLUMN_NOTE_UPDATED, updatedTime);

        // Insert or Replace (Upsert)
        db.insertWithOnConflict(TABLE_NOTES, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
    }

    public String getNoteByDate(String date) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_NOTES, new String[]{COLUMN_NOTE_CONTENT},
                COLUMN_NOTE_DATE + " = ?", new String[]{date}, null, null, null);

        String content = "";
        if (cursor != null && cursor.moveToFirst()) {
            content = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTE_CONTENT));
            cursor.close();
        }
        db.close();
        return content;
    }
}
