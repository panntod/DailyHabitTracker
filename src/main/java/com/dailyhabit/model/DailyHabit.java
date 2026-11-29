package com.dailyhabit.model;

/** Habit harian (Inheritance dari Habit). */
public class DailyHabit extends Habit {

    public DailyHabit(int userId, String namaHabit, String deskripsi, Category category, int target) {
        super(userId, namaHabit, deskripsi, category, target);
    }

    @Override
    public double getProgress() {
        if (getTarget() <= 0) return 0.0;
        int current = getCompletedCount();
        if (current == 0 && isCompletedToday()) current = 1;
        return Math.min(100.0, ((double) current / getTarget()) * 100.0);
    }

    @Override
    public String getHabitType() { return "DAILY"; }
}
