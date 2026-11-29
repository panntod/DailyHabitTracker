package com.dailyhabit.controller;

import com.dailyhabit.model.Habit;
import com.dailyhabit.model.User;
import com.dailyhabit.service.HabitService;
import com.dailyhabit.service.ProgressService;
import com.dailyhabit.service.StatisticsService;

import javax.swing.*;
import java.util.List;
import java.util.function.Consumer;

public class ProgressController {
    private final HabitService habitService;
    private final ProgressService progressService;
    private final StatisticsService statisticsService;

    public ProgressController() {
        this.habitService = new HabitService();
        this.progressService = new ProgressService();
        this.statisticsService = new StatisticsService();
    }

    public ProgressController(HabitService habitService, ProgressService progressService, StatisticsService statisticsService) {
        this.habitService = habitService;
        this.progressService = progressService;
        this.statisticsService = statisticsService;
    }

    public void loadDashboardData(Consumer<DashboardData> onSuccess, Consumer<String> onError) {
        User user = LoginController.getCurrentUser();
        if (user == null) {
            onError.accept("Pengguna belum login.");
            return;
        }

        SwingWorker<DashboardData, Void> worker = new SwingWorker<>() {
            @Override
            protected DashboardData doInBackground() throws Exception {
                List<Habit> habits = habitService.getHabitsByUser(user.getId(), true);
                ProgressService.DailySummary summary = progressService.calculateDailySummary(user.getId(), habits);
                StatisticsService.StreakInfo streak = statisticsService.calculateStreaks(user.getId());
                return new DashboardData(habits, summary, streak);
            }

            @Override
            protected void done() {
                try {
                    onSuccess.accept(get());
                } catch (Exception e) {
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    onError.accept(cause.getMessage());
                }
            }
        };
        worker.execute();
    }

    public void loadStatisticsData(Consumer<StatisticsData> onSuccess, Consumer<String> onError) {
        User user = LoginController.getCurrentUser();
        if (user == null) {
            onError.accept("Pengguna belum login.");
            return;
        }

        SwingWorker<StatisticsData, Void> worker = new SwingWorker<>() {
            @Override
            protected StatisticsData doInBackground() throws Exception {
                int total = statisticsService.getTotalCompletions(user.getId());
                int weekly = statisticsService.getWeeklyCompletions(user.getId());
                int monthly = statisticsService.getMonthlyCompletions(user.getId());
                String consistent = statisticsService.getMostConsistentHabitName(user.getId());
                StatisticsService.StreakInfo streak = statisticsService.calculateStreaks(user.getId());

                List<Habit> habits = habitService.getHabitsByUser(user.getId(), true);
                ProgressService.DailySummary summary = progressService.calculateDailySummary(user.getId(), habits);

                return new StatisticsData(total, weekly, monthly, consistent, streak, summary);
            }

            @Override
            protected void done() {
                try {
                    onSuccess.accept(get());
                } catch (Exception e) {
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    onError.accept(cause.getMessage());
                }
            }
        };
        worker.execute();
    }

    public static class DashboardData {
        private final List<Habit> habits;
        private final ProgressService.DailySummary summary;
        private final StatisticsService.StreakInfo streak;

        public DashboardData(List<Habit> habits, ProgressService.DailySummary summary, StatisticsService.StreakInfo streak) {
            this.habits = habits;
            this.summary = summary;
            this.streak = streak;
        }

        public List<Habit> getHabits() {
            return habits;
        }

        public ProgressService.DailySummary getSummary() {
            return summary;
        }

        public StatisticsService.StreakInfo getStreak() {
            return streak;
        }
    }

    public static class StatisticsData {
        private final int totalCompletions;
        private final int weeklyCompletions;
        private final int monthlyCompletions;
        private final String mostConsistentHabit;
        private final StatisticsService.StreakInfo streakInfo;
        private final ProgressService.DailySummary dailySummary;

        public StatisticsData(int totalCompletions, int weeklyCompletions, int monthlyCompletions,
                              String mostConsistentHabit, StatisticsService.StreakInfo streakInfo,
                              ProgressService.DailySummary dailySummary) {
            this.totalCompletions = totalCompletions;
            this.weeklyCompletions = weeklyCompletions;
            this.monthlyCompletions = monthlyCompletions;
            this.mostConsistentHabit = mostConsistentHabit;
            this.streakInfo = streakInfo;
            this.dailySummary = dailySummary;
        }

        public int getTotalCompletions() {
            return totalCompletions;
        }

        public int getWeeklyCompletions() {
            return weeklyCompletions;
        }

        public int getMonthlyCompletions() {
            return monthlyCompletions;
        }

        public String getMostConsistentHabit() {
            return mostConsistentHabit;
        }

        public StatisticsService.StreakInfo getStreakInfo() {
            return streakInfo;
        }

        public ProgressService.DailySummary getDailySummary() {
            return dailySummary;
        }
    }
}
