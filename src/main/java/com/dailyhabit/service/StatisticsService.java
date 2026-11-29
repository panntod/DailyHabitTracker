package com.dailyhabit.service;

import com.dailyhabit.repository.HabitLogRepository;
import com.dailyhabit.util.DateUtils;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class StatisticsService {
    private final HabitLogRepository habitLogRepository;

    public StatisticsService() {
        this.habitLogRepository = new HabitLogRepository();
    }

    public StatisticsService(HabitLogRepository habitLogRepository) {
        this.habitLogRepository = habitLogRepository;
    }

    public int getTotalCompletions(int userId) throws SQLException {
        return habitLogRepository.getTotalCompletionsByUser(userId);
    }

    public int getWeeklyCompletions(int userId) throws SQLException {
        LocalDate today = LocalDate.now();
        LocalDate startOfWeek = DateUtils.getStartOfWeek(today);
        LocalDate endOfWeek = DateUtils.getEndOfWeek(today);
        return habitLogRepository.countCompletionsByUserBetween(userId, startOfWeek, endOfWeek);
    }

    public int getMonthlyCompletions(int userId) throws SQLException {
        LocalDate today = LocalDate.now();
        LocalDate startOfMonth = DateUtils.getStartOfMonth(today);
        LocalDate endOfMonth = DateUtils.getEndOfMonth(today);
        return habitLogRepository.countCompletionsByUserBetween(userId, startOfMonth, endOfMonth);
    }

    public String getMostConsistentHabitName(int userId) throws SQLException {
        Map<String, Integer> map = habitLogRepository.getMostConsistentHabit(userId);
        if (map.isEmpty()) {
            return "Belum ada data";
        }
        Map.Entry<String, Integer> entry = map.entrySet().iterator().next();
        return entry.getKey() + " (" + entry.getValue() + " kali)";
    }

    public StreakInfo calculateStreaks(int userId) throws SQLException {
        List<LocalDate> dates = habitLogRepository.getDistinctCompletionDatesByUser(userId);
        if (dates.isEmpty()) {
            return new StreakInfo(0, 0);
        }

        // Dates are sorted descending from repository
        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);

        int currentStreak = 0;
        int longestStreak = 0;

        // Determine current streak
        LocalDate checkDate = dates.contains(today) ? today : (dates.contains(yesterday) ? yesterday : null);

        if (checkDate != null) {
            currentStreak = 1;
            LocalDate expected = checkDate.minusDays(1);
            for (LocalDate d : dates) {
                if (d.equals(checkDate)) continue;
                if (d.equals(expected)) {
                    currentStreak++;
                    expected = expected.minusDays(1);
                } else if (d.isBefore(expected)) {
                    break;
                }
            }
        }

        // Determine longest streak across all recorded dates
        // Reverse to ascending order for longest streak scan
        Collections.sort(dates);
        int runningStreak = 0;
        LocalDate previousDate = null;

        for (LocalDate d : dates) {
            if (previousDate == null) {
                runningStreak = 1;
            } else {
                long daysBetween = ChronoUnit.DAYS.between(previousDate, d);
                if (daysBetween == 1) {
                    runningStreak++;
                } else if (daysBetween > 1) {
                    runningStreak = 1;
                }
            }
            if (runningStreak > longestStreak) {
                longestStreak = runningStreak;
            }
            previousDate = d;
        }

        return new StreakInfo(currentStreak, Math.max(currentStreak, longestStreak));
    }

    public static class StreakInfo {
        private final int currentStreak;
        private final int longestStreak;

        public StreakInfo(int currentStreak, int longestStreak) {
            this.currentStreak = currentStreak;
            this.longestStreak = longestStreak;
        }

        public int getCurrentStreak() {
            return currentStreak;
        }

        public int getLongestStreak() {
            return longestStreak;
        }
    }
}
