package com.dailyhabit.service;

import com.dailyhabit.model.Category;
import com.dailyhabit.model.DailyHabit;
import com.dailyhabit.model.FrequencyHabit;
import com.dailyhabit.model.Habit;
import com.dailyhabit.model.HabitLog;
import com.dailyhabit.model.WeeklyHabit;
import com.dailyhabit.repository.CategoryRepository;
import com.dailyhabit.repository.HabitLogRepository;
import com.dailyhabit.repository.HabitRepository;
import com.dailyhabit.util.ValidationUtils;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class HabitService {
    private final HabitRepository habitRepository;
    private final HabitLogRepository habitLogRepository;
    private final CategoryRepository categoryRepository;
    private final ProgressService progressService;

    public HabitService() {
        this.habitRepository = new HabitRepository();
        this.habitLogRepository = new HabitLogRepository();
        this.categoryRepository = new CategoryRepository();
        this.progressService = new ProgressService(habitLogRepository);
    }

    public Habit createHabit(int userId, String name, String description, int categoryId,
                             String habitType, int target) throws Exception {
        return createHabit(userId, name, description, categoryId, habitType, target, null);
    }

    public Habit createHabit(int userId, String name, String description, int categoryId,
                             String habitType, int target, List<String> jadwalWaktu) throws Exception {
        ValidationUtils.requireNotBlank(name, "Nama Habit");
        ValidationUtils.requirePositive(target, "Target");

        Category category = categoryRepository.findById(categoryId);
        if (category == null) {
            throw new IllegalArgumentException("Kategori tidak valid.");
        }

        Habit habit;
        if ("WEEKLY".equalsIgnoreCase(habitType)) {
            habit = new WeeklyHabit(userId, name.trim(), description != null ? description.trim() : "", category, target);
        } else if ("FREQUENCY".equalsIgnoreCase(habitType)) {
            FrequencyHabit frequencyHabit = new FrequencyHabit(userId, name.trim(), description != null ? description.trim() : "", category, target);
            frequencyHabit.setJadwalWaktu(jadwalWaktu);
            requireSchedule(frequencyHabit);
            habit = frequencyHabit;
        } else {
            habit = new DailyHabit(userId, name.trim(), description != null ? description.trim() : "", category, target);
        }

        Habit saved = habitRepository.save(habit);
        if (saved == null) {
            throw new SQLException("Gagal menyimpan habit.");
        }
        return saved;
    }

    public boolean updateHabit(Habit habit) throws Exception {
        if (habit == null) return false;
        ValidationUtils.requireNotBlank(habit.getNamaHabit(), "Nama Habit");
        ValidationUtils.requirePositive(habit.getTarget(), "Target");
        if (habit.getCategory() == null || habit.getCategory().getId() <= 0) {
            throw new IllegalArgumentException("Kategori tidak valid.");
        }

        if (habit instanceof FrequencyHabit) {
            requireSchedule((FrequencyHabit) habit);
        }

        return habitRepository.update(habit);
    }

    private static void requireSchedule(FrequencyHabit habit) {
        if (habit.getJadwalWaktu().isEmpty()) {
            throw new IllegalArgumentException("Habit Frekuensi harus memiliki minimal satu waktu jadwal.");
        }
    }

    public boolean deleteHabit(int habitId, int userId) throws Exception {
        return habitRepository.delete(habitId, userId);
    }

    public Habit getHabitById(int habitId, int userId) throws Exception {
        Habit habit = habitRepository.findById(habitId, userId);
        if (habit != null) {
            progressService.enrichHabitProgress(habit);
        }
        return habit;
    }

    public List<Habit> getHabitsByUser(int userId, boolean activeOnly) throws Exception {
        List<Habit> habits = habitRepository.findAllByUser(userId, activeOnly);
        progressService.enrichHabitsProgress(habits);
        return habits;
    }

    public List<Habit> searchHabits(int userId, String keyword) throws Exception {
        List<Habit> habits = habitRepository.searchByUser(userId, keyword != null ? keyword.trim() : "");
        progressService.enrichHabitsProgress(habits);
        return habits;
    }

    public boolean completeHabit(int habitId, LocalDate date) throws Exception {
        if (date == null) {
            date = LocalDate.now();
        }
        if (habitLogRepository.isCompletedOnDate(habitId, date)) {
            throw new IllegalStateException("Habit ini sudah diselesaikan pada tanggal " + date + ".");
        }
        HabitLog log = new HabitLog(habitId, date, "COMPLETED");
        return habitLogRepository.save(log);
    }

    public boolean undoCompletion(int habitId, LocalDate date) throws Exception {
        if (date == null) {
            date = LocalDate.now();
        }
        return habitLogRepository.delete(habitId, date);
    }

    public List<Category> getAllCategories() throws Exception {
        return categoryRepository.findAll();
    }

    public List<HabitLog> getHistoryLogs(int userId, LocalDate start, LocalDate end, Integer categoryId) throws Exception {
        return habitLogRepository.getLogsByUser(userId, start, end, categoryId);
    }
}
