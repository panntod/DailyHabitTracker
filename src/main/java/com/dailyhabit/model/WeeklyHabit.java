package com.dailyhabit.model;

import java.time.LocalDateTime;

/**
 * Represents a weekly habit.
 * Inherits from Habit and calculates progress against a weekly frequency target
 * (e.g., 3 or 5 days completed in the current week).
 */
public class WeeklyHabit extends Habit {

    public WeeklyHabit() {
        super();
    }

    public WeeklyHabit(int idHabit, int userId, String namaHabit, String deskripsi,
                       Category category, int target, LocalDateTime createdAt, boolean active) {
        super(idHabit, userId, namaHabit, deskripsi, category, target, createdAt, active);
    }

    public WeeklyHabit(int userId, String namaHabit, String deskripsi, Category category, int target) {
        super(userId, namaHabit, deskripsi, category, target);
    }

    @Override
    public String getHabitType() {
        return "WEEKLY";
    }

    /**
     * Polymorphic implementation:
     * Weekly habit progress is based on total completions achieved in the current week
     * divided by the weekly target.
     */
    @Override
    public double getProgress() {
        if (getTarget() <= 0) {
            return 0.0;
        }
        double percentage = ((double) getCompletedCount() / getTarget()) * 100.0;
        return Math.min(100.0, Math.max(0.0, percentage));
    }
}
