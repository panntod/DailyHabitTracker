package com.dailyhabit.controller;

import com.dailyhabit.model.Category;
import com.dailyhabit.model.Habit;
import com.dailyhabit.repository.CategoryRepository;
import com.dailyhabit.repository.HabitLogRepository;
import com.dailyhabit.repository.HabitRepository;

import java.time.LocalDate;
import java.util.List;

/**
 * Semua yang berhubungan dengan habit milik satu user: tambah, ubah, hapus, cari,
 * serta menyelesaikan / membatalkan habit hari ini.
 * Dipakai oleh DailyHabitPanel dan ManageHabitPanel.
 */
public class HabitController {
    private final HabitRepository habits = new HabitRepository();
    private final HabitLogRepository logs = new HabitLogRepository();
    private final CategoryRepository categories = new CategoryRepository();
    private final int userId;

    public HabitController(int userId) {
        this.userId = userId;
    }

    public List<Category> categories() {
        return categories.findAll();
    }

    /** Habit aktif milik user, dengan completedCount dan completedToday sudah terisi. */
    public List<Habit> todayHabits() {
        LocalDate today = LocalDate.now();
        // TODO:
        //  1. habits.findByUser(userId)
        //  2. untuk tiap habit: setCompletedToday(logs.exists(habitId, today))
        //  3. untuk habit mingguan: setCompletedCount(logs.countByHabitBetween(habitId, awal minggu, akhir minggu))
        //     (pakai DateUtils.startOfWeek / endOfWeek)
        throw new UnsupportedOperationException("TODO");
    }

    public List<Habit> search(String keyword) {
        return habits.search(userId, keyword);
    }

    public Habit add(String name, String desc, int categoryId, String type, int target) {
        // TODO:
        //  1. validasi pakai ValidationUtils
        //  2. buat DailyHabit atau WeeklyHabit sesuai type ("DAILY" / "WEEKLY")
        //  3. habits.insert(habit)
        throw new UnsupportedOperationException("TODO");
    }

    public boolean edit(Habit habit) {
        // TODO: validasi, lalu habits.update(habit)
        throw new UnsupportedOperationException("TODO");
    }

    public boolean remove(int habitId) {
        // TODO: habits.delete(habitId, userId)  (UI wajib konfirmasi ganda; log ikut terhapus lewat CASCADE)
        throw new UnsupportedOperationException("TODO");
    }

    public boolean complete(int habitId) {
        // TODO:
        //  1. pastikan habit milik user: habits.findById(habitId, userId)
        //  2. tolak jika sudah selesai hari ini: logs.exists(habitId, today)
        //  3. logs.insert(habitId, today)
        throw new UnsupportedOperationException("TODO");
    }

    public boolean undo(int habitId) {
        // TODO: pastikan habit milik user, lalu logs.delete(habitId, today)
        throw new UnsupportedOperationException("TODO");
    }
}
