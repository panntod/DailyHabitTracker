package com.dailyhabit.service;

import com.dailyhabit.model.DailyHabit;
import com.dailyhabit.model.FrequencyHabit;
import com.dailyhabit.model.Habit;
import com.dailyhabit.model.WeeklyHabit;
import com.dailyhabit.repository.HabitLogRepository;
import com.dailyhabit.util.DateUtils;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class ProgressService {
    private final HabitLogRepository habitLogRepository;

    public ProgressService() {
        this.habitLogRepository = new HabitLogRepository();
    }

    public ProgressService(HabitLogRepository habitLogRepository) {
        this.habitLogRepository = habitLogRepository;
    }

    /**
     * Enriches a habit with its actual database-driven progress state.
     * Demonstrates Polymorphism: getProgress() will produce different calculations
     * based on whether it is a DailyHabit or WeeklyHabit.
     */
    public void enrichHabitProgress(Habit habit) throws SQLException {
        if (habit == null) return;
        LocalDate today = LocalDate.now();

        if (habit instanceof DailyHabit) {
            int countToday = habitLogRepository.countCompletionsOnDate(habit.getIdHabit(), today);
            habit.setCompletedCount(countToday);
            habit.setCompletedToday(countToday >= habit.getTarget());
        } else if (habit instanceof WeeklyHabit) {
            boolean doneToday = habitLogRepository.isCompletedOnDate(habit.getIdHabit(), today);
            habit.setCompletedToday(doneToday);
            LocalDate startOfWeek = DateUtils.getStartOfWeek(today);
            LocalDate endOfWeek = DateUtils.getEndOfWeek(today);
            int countThisWeek = habitLogRepository.countCompletionsBetween(habit.getIdHabit(), startOfWeek, endOfWeek);
            habit.setCompletedCount(countThisWeek);
        }
        if (habit instanceof FrequencyHabit) {
            habit.setCompletedCount(habit.isCompletedToday() ? habit.getTarget() : 0);
        }
    }

    public void enrichHabitsProgress(List<Habit> habits) throws SQLException {
        if (habits == null) return;
        for (Habit h : habits) {
            enrichHabitProgress(h);
        }
    }

    public DailySummary calculateDailySummary(int userId, List<Habit> habits) throws SQLException {
        LocalDate today = LocalDate.now();
        int total = habits != null ? habits.size() : 0;
        int completed = 0;

        if (habits != null) {
            for (Habit h : habits) {
                if (h.isCompletedToday()) {
                    completed++;
                }
            }
        }

        int pending = Math.max(0, total - completed);
        double percentage = total > 0 ? ((double) completed / total) * 100.0 : 0.0;

        return new DailySummary(total, completed, pending, percentage);
    }

    public static class DailySummary {
        private final int totalHabits;
        private final int completedHabits;
        private final int pendingHabits;
        private final double percentage;

        public DailySummary(int totalHabits, int completedHabits, int pendingHabits, double percentage) {
            this.totalHabits = totalHabits;
            this.completedHabits = completedHabits;
            this.pendingHabits = pendingHabits;
            this.percentage = percentage;
        }

        public int getTotalHabits() {
            return totalHabits;
        }

        public int getCompletedHabits() {
            return completedHabits;
        }

        public int getPendingHabits() {
            return pendingHabits;
        }

        public double getPercentage() {
            return percentage;
        }
    }
}
