package com.dailyhabit.repository;

import com.dailyhabit.model.Habit;

import java.util.List;
import java.util.Optional;

/**
 * Akses data tabel habits (CRUD).
 * Saat membaca baris, buat DailyHabit atau WeeklyHabit sesuai kolom habit_type.
 */
public class HabitRepository {

    public Habit insert(Habit habit) {
        // TODO: INSERT INTO habits (...) VALUES (...) RETURNING id
        throw new UnsupportedOperationException("TODO");
    }

    public List<Habit> findByUser(int userId) {
        // TODO: SELECT ... FROM habits JOIN categories WHERE user_id = ? AND is_active
        throw new UnsupportedOperationException("TODO");
    }

    public Optional<Habit> findById(int habitId, int userId) {
        // TODO: pastikan habit milik user (multi-user isolation)
        throw new UnsupportedOperationException("TODO");
    }

    public List<Habit> search(int userId, String keyword) {
        // TODO: WHERE user_id = ? AND (name ILIKE ? OR category.name ILIKE ?)
        throw new UnsupportedOperationException("TODO");
    }

    public boolean update(Habit habit) {
        // TODO: UPDATE habits SET ... WHERE id = ? AND user_id = ?
        throw new UnsupportedOperationException("TODO");
    }

    public boolean delete(int habitId, int userId) {
        // TODO: DELETE FROM habits WHERE id = ? AND user_id = ? (log ikut terhapus via CASCADE)
        throw new UnsupportedOperationException("TODO");
    }
}
