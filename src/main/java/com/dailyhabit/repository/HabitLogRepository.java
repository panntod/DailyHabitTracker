package com.dailyhabit.repository;

import com.dailyhabit.model.HabitLog;

import java.time.LocalDate;
import java.util.List;

/** Akses data tabel habit_logs. */
public class HabitLogRepository {

    public boolean insert(int habitId, LocalDate date) {
        // TODO: INSERT INTO habit_logs (habit_id, completion_date) VALUES (?, ?)
        //       UNIQUE(habit_id, completion_date) mencegah penyelesaian ganda
        throw new UnsupportedOperationException("TODO");
    }

    public boolean delete(int habitId, LocalDate date) {
        // TODO: DELETE FROM habit_logs WHERE habit_id = ? AND completion_date = ?  (Undo)
        throw new UnsupportedOperationException("TODO");
    }

    public boolean exists(int habitId, LocalDate date) {
        // TODO: SELECT 1 FROM habit_logs WHERE habit_id = ? AND completion_date = ?
        throw new UnsupportedOperationException("TODO");
    }

    /** Riwayat untuk tabel History. categoryId, start, end boleh null (tanpa filter). */
    public List<HabitLog> findHistory(int userId, Integer categoryId, LocalDate start, LocalDate end) {
        // TODO: JOIN habit_logs, habits, categories dengan filter opsional
        throw new UnsupportedOperationException("TODO");
    }

    public int countBetween(int userId, LocalDate start, LocalDate end) {
        // TODO: COUNT log milik user pada rentang tanggal
        throw new UnsupportedOperationException("TODO");
    }

    public int countByHabitBetween(int habitId, LocalDate start, LocalDate end) {
        // TODO: dipakai untuk completedCount WeeklyHabit
        throw new UnsupportedOperationException("TODO");
    }

    public List<LocalDate> findDistinctCompletionDates(int userId) {
        // TODO: SELECT DISTINCT completion_date ... ORDER BY completion_date  (untuk streak)
        throw new UnsupportedOperationException("TODO");
    }
}
