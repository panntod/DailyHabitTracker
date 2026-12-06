package com.dailyhabit.repository;

import com.dailyhabit.config.DatabaseConnection;
import com.dailyhabit.model.Category;
import com.dailyhabit.model.DailyHabit;
import com.dailyhabit.model.FrequencyHabit;
import com.dailyhabit.model.Habit;
import com.dailyhabit.model.WeeklyHabit;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class HabitRepository {
    private final DatabaseConnection dbConnection;

    public HabitRepository() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    public Habit save(Habit habit) throws SQLException {
        String sql = "INSERT INTO habits (user_id, category_id, name, description, habit_type, target, created_at, is_active, schedule_times) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) RETURNING id, created_at";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, habit.getUserId());
            ps.setInt(2, habit.getCategory().getId());
            ps.setString(3, habit.getNamaHabit());
            ps.setString(4, habit.getDeskripsi());
            ps.setString(5, habit.getHabitType());
            ps.setInt(6, habit.getTarget());
            LocalDateTime now = habit.getCreatedAt() != null ? habit.getCreatedAt() : LocalDateTime.now();
            ps.setTimestamp(7, Timestamp.valueOf(now));
            ps.setBoolean(8, habit.isActive());
            ps.setString(9, scheduleOf(habit));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    habit.setIdHabit(rs.getInt("id"));
                    habit.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                    return habit;
                }
            }
        }
        return null;
    }

    public boolean update(Habit habit) throws SQLException {
        String sql = "UPDATE habits SET category_id = ?, name = ?, description = ?, habit_type = ?, target = ?, is_active = ?, schedule_times = ? " +
                     "WHERE id = ? AND user_id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, habit.getCategory().getId());
            ps.setString(2, habit.getNamaHabit());
            ps.setString(3, habit.getDeskripsi());
            ps.setString(4, habit.getHabitType());
            ps.setInt(5, habit.getTarget());
            ps.setBoolean(6, habit.isActive());
            ps.setString(7, scheduleOf(habit));
            ps.setInt(8, habit.getIdHabit());
            ps.setInt(9, habit.getUserId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int habitId, int userId) throws SQLException {
        String sql = "DELETE FROM habits WHERE id = ? AND user_id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, habitId);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

    public Habit findById(int habitId, int userId) throws SQLException {
        String sql = "SELECT h.id, h.user_id, h.category_id, c.name AS category_name, " +
                     "h.name, h.description, h.habit_type, h.target, h.created_at, h.is_active, h.schedule_times " +
                     "FROM habits h " +
                     "JOIN categories c ON h.category_id = c.id " +
                     "WHERE h.id = ? AND h.user_id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, habitId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToHabit(rs);
                }
            }
        }
        return null;
    }

    public List<Habit> findAllByUser(int userId, boolean activeOnly) throws SQLException {
        List<Habit> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT h.id, h.user_id, h.category_id, c.name AS category_name, " +
                "h.name, h.description, h.habit_type, h.target, h.created_at, h.is_active, h.schedule_times " +
                "FROM habits h " +
                "JOIN categories c ON h.category_id = c.id " +
                "WHERE h.user_id = ? "
        );
        if (activeOnly) {
            sql.append("AND h.is_active = TRUE ");
        }
        sql.append("ORDER BY h.created_at DESC");

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToHabit(rs));
                }
            }
        }
        return list;
    }

    public List<Habit> searchByUser(int userId, String keyword) throws SQLException {
        List<Habit> list = new ArrayList<>();
        String sql = "SELECT h.id, h.user_id, h.category_id, c.name AS category_name, " +
                     "h.name, h.description, h.habit_type, h.target, h.created_at, h.is_active, h.schedule_times " +
                     "FROM habits h " +
                     "JOIN categories c ON h.category_id = c.id " +
                     "WHERE h.user_id = ? AND (LOWER(h.name) LIKE LOWER(?) OR LOWER(c.name) LIKE LOWER(?)) " +
                     "ORDER BY h.created_at DESC";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            String pattern = "%" + keyword + "%";
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToHabit(rs));
                }
            }
        }
        return list;
    }

    public int countActiveByUser(int userId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM habits WHERE user_id = ? AND is_active = TRUE";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    /** Teks jadwal untuk kolom schedule_times; null untuk habit selain FREQUENCY. */
    private static String scheduleOf(Habit habit) {
        if (habit instanceof FrequencyHabit) {
            return ((FrequencyHabit) habit).getJadwalAsString();
        }
        return null;
    }

    private Habit mapRowToHabit(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        int userId = rs.getInt("user_id");
        int categoryId = rs.getInt("category_id");
        String categoryName = rs.getString("category_name");
        String name = rs.getString("name");
        String description = rs.getString("description");
        String habitType = rs.getString("habit_type");
        int target = rs.getInt("target");
        Timestamp ts = rs.getTimestamp("created_at");
        LocalDateTime createdAt = ts != null ? ts.toLocalDateTime() : LocalDateTime.now();
        boolean isActive = rs.getBoolean("is_active");

        Category category = new Category(categoryId, categoryName);

        Habit habit;
        if ("WEEKLY".equalsIgnoreCase(habitType)) {
            habit = new WeeklyHabit(id, userId, name, description, category, target, createdAt, isActive);
        } else if ("FREQUENCY".equalsIgnoreCase(habitType)) {
            FrequencyHabit frequencyHabit = new FrequencyHabit(id, userId, name, description, category, target, createdAt, isActive);
            frequencyHabit.setJadwalFromString(rs.getString("schedule_times"));
            habit = frequencyHabit;
        } else {
            habit = new DailyHabit(id, userId, name, description, category, target, createdAt, isActive);
        }
        return habit;
    }
}
