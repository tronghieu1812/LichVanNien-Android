package com.lichvannien.utilities;

public class Holiday {

    private final String name;
    private final int day;
    private final int month;
    private final int year;
    private final boolean lunar;
    private final String description;

    public Holiday(String name, int day, int month,
                   int year, boolean lunar, String description) {

        this.name = name;
        this.day = day;
        this.month = month;
        this.year = year;
        this.lunar = lunar;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public int getDay() {
        return day;
    }

    public int getMonth() {
        return month;
    }

    public int getYear() {
        return year;
    }

    public boolean isLunar() {
        return lunar;
    }

    public String getDescription() {
        return description;
    }
}