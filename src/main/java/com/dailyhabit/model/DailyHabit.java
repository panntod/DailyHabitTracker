package com.dailyhabit.model;

import java.time.LocalDateTime;

/**
 * Represents a daily habit.
 * Inherits from Habit and calculates progress against a daily completion target.
 */
public class DailyHabit extends Habit {

    public DailyHabit() {
        super();
    }

    public DailyHabit(int idHabit, int userId, String namaHabit, String deskripsi,
                      Category category, int target, LocalDateTime createdAt, boolean active) {
        super(idHabit, userId, namaHabit, deskripsi, category, target, createdAt, active);
    }

    public DailyHabit(int userId, String namaHabit, String deskripsi, Category category, int target) {
        super(userId, namaHabit, deskripsi, category, target);
    }

    @Override
    public String getHabitType() {
        return "DAILY";
    }

    /**
     * Polymorphic implementation:
     * Daily habit progress is based on today's completion status and daily target.
     * If completed today, it counts towards the daily target.
     */
    @Override
    public double getProgress() {
        if (getTarget() <= 0) {
            return 0.0;
        }
        // If completedToday is true and completedCount hasn't been set specifically,
        // we count completedToday as at least 1.
        int current = getCompletedCount();
        if (current == 0 && isCompletedToday()) {
            current = 1;
        }
        double percentage = ((double) current / getTarget()) * 100.0;
        return Math.min(100.0, Math.max(0.0, percentage));
    }
}
