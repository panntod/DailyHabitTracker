package com.dailyhabit.controller;

import com.dailyhabit.model.Habit;
import com.dailyhabit.model.HabitLog;
import com.dailyhabit.repository.HabitLogRepository;
import com.dailyhabit.util.DateUtils;
import com.dailyhabit.util.StreakCalculator;

import java.time.LocalDate;
import java.util.List;

/**
 * Angka-angka untuk Dashboard (progres hari ini), Statistik, dan Riwayat.
 * Dipakai oleh DashboardFrame, StatisticsPanel, dan HistoryPanel.
 */
public class ProgressController {
    private final HabitController habitController;
    private final HabitLogRepository logs = new HabitLogRepository();
    private final int userId;

    public ProgressController(int userId) {
        this.userId = userId;
        this.habitController = new HabitController(userId);
    }

    // ---- Dashboard: progres habit hari ini ----

    public List<Habit> habitsToday() {
        return habitController.todayHabits();
    }

    public int totalActive() {
        return habitsToday().size();
    }

    /** Jumlah habit yang progresnya sudah 100%. */
    public long completedToday() {
        return habitsToday().stream().filter(h -> h.getProgress() >= 100.0).count();
    }

    public long remainingToday() {
        List<Habit> habits = habitsToday();
        return habits.size() - habits.stream().filter(h -> h.getProgress() >= 100.0).count();
    }

    /**
     * Rata-rata progres semua habit. Tiap habit menghitung progresnya sendiri
     * (DailyHabit dan WeeklyHabit berbeda), kita cukup memanggil getProgress().
     */
    public double overallProgress() {
        List<Habit> habits = habitsToday();
        if (habits.isEmpty()) return 0.0;
        double sum = 0;
        for (Habit h : habits) sum += h.getProgress();
        return sum / habits.size();
    }

    // ---- Statistik ----

    public int totalCompletions() {
        return logs.countBetween(userId, LocalDate.of(2000, 1, 1), LocalDate.now());
    }

    public int thisWeek() {
        LocalDate today = LocalDate.now();
        return logs.countBetween(userId, DateUtils.startOfWeek(today), DateUtils.endOfWeek(today));
    }

    public int thisMonth() {
        LocalDate today = LocalDate.now();
        return logs.countBetween(userId, DateUtils.startOfMonth(today), DateUtils.endOfMonth(today));
    }

    public int currentStreak() {
        return StreakCalculator.currentStreak(logs.findDistinctCompletionDates(userId), LocalDate.now());
    }

    public int longestStreak() {
        return StreakCalculator.longestStreak(logs.findDistinctCompletionDates(userId));
    }

    public String mostConsistentHabit() {
        // TODO: habit dengan jumlah log terbanyak (GROUP BY habit_id)
        throw new UnsupportedOperationException("TODO");
    }

    // ---- Riwayat ----

    /** categoryId, start, dan end boleh null (artinya tanpa filter). */
    public List<HabitLog> history(Integer categoryId, LocalDate start, LocalDate end) {
        return logs.findHistory(userId, categoryId, start, end);
    }
}
