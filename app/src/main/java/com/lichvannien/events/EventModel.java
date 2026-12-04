package com.lichvannien.events;

import java.io.Serializable;

public class EventModel implements Serializable {
    private long id;
    private String title;
    private String description;
    private String eventDate; // yyyy-MM-dd
    private String eventTime; // HH:mm
    private String color;     // Hex color code e.g. #2563EB
    private boolean isReminder;
    private String reminderTime; // yyyy-MM-dd HH:mm

    public EventModel() {}

    public EventModel(String title, String description, String eventDate, String eventTime, String color, boolean isReminder, String reminderTime) {
        this.title = title;
        this.description = description;
        this.eventDate = eventDate;
        this.eventTime = eventTime;
        this.color = color;
        this.isReminder = isReminder;
        this.reminderTime = reminderTime;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getEventDate() { return eventDate; }
    public void setEventDate(String eventDate) { this.eventDate = eventDate; }

    public String getEventTime() { return eventTime; }
    public void setEventTime(String eventTime) { this.eventTime = eventTime; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public boolean isReminder() { return isReminder; }
    public void setReminder(boolean reminder) { isReminder = reminder; }

    public String getReminderTime() { return reminderTime; }
    public void setReminderTime(String reminderTime) { this.reminderTime = reminderTime; }
}
