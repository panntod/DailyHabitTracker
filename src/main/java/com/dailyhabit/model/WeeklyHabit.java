package com.dailyhabit.model;

/** Habit mingguan: akumulasi penyelesaian dalam satu minggu kalender (Senin-Minggu). */
public class WeeklyHabit extends Habit {

    public WeeklyHabit(int userId, String namaHabit, String deskripsi, Category category, int target) {
        super(userId, namaHabit, deskripsi, category, target);
    }

    @Override
    public double getProgress() {
        if (getTarget() <= 0) return 0.0;
        return Math.min(100.0, ((double) getCompletedCount() / getTarget()) * 100.0);
    }

    @Override
    public String getHabitType() { return "WEEKLY"; }
}
