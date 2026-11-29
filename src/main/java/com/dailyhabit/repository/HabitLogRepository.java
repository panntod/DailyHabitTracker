package com.dailyhabit.repository;

import com.dailyhabit.config.DatabaseConnection;
import com.dailyhabit.model.HabitLog;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class HabitLogRepository {
    private final DatabaseConnection dbConnection;

    public HabitLogRepository() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    public boolean save(HabitLog log) throws SQLException {
        String sql = "INSERT INTO habit_logs (habit_id, completion_date, status, created_at) " +
                     "VALUES (?, ?, ?, ?) " +
                     "ON CONFLICT (habit_id, completion_date) DO NOTHING";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, log.getHabitId());
            ps.setDate(2, Date.valueOf(log.getCompletionDate()));
            ps.setString(3, log.getStatus() != null ? log.getStatus() : "COMPLETED");
            LocalDateTime now = log.getCreatedAt() != null ? log.getCreatedAt() : LocalDateTime.now();
            ps.setTimestamp(4, Timestamp.valueOf(now));
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int habitId, LocalDate date) throws SQLException {
        String sql = "DELETE FROM habit_logs WHERE habit_id = ? AND completion_date = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, habitId);
            ps.setDate(2, Date.valueOf(date));
            return ps.executeUpdate() > 0;
        }
    }

    public boolean isCompletedOnDate(int habitId, LocalDate date) throws SQLException {
        String sql = "SELECT 1 FROM habit_logs WHERE habit_id = ? AND completion_date = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, habitId);
            ps.setDate(2, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int countCompletionsBetween(int habitId, LocalDate start, LocalDate end) throws SQLException {
        String sql = "SELECT COUNT(*) FROM habit_logs WHERE habit_id = ? AND completion_date BETWEEN ? AND ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, habitId);
            ps.setDate(2, Date.valueOf(start));
            ps.setDate(3, Date.valueOf(end));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    public List<HabitLog> getLogsByUser(int userId, LocalDate startDate, LocalDate endDate, Integer categoryId) throws SQLException {
        List<HabitLog> logs = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT hl.id, hl.habit_id, hl.completion_date, hl.status, hl.created_at, " +
                "h.name AS habit_name, h.habit_type, c.name AS category_name " +
                "FROM habit_logs hl " +
                "JOIN habits h ON hl.habit_id = h.id " +
                "JOIN categories c ON h.category_id = c.id " +
                "WHERE h.user_id = ? "
        );

        if (startDate != null) {
            sql.append("AND hl.completion_date >= ? ");
        }
        if (endDate != null) {
            sql.append("AND hl.completion_date <= ? ");
        }
        if (categoryId != null && categoryId > 0) {
            sql.append("AND h.category_id = ? ");
        }
        sql.append("ORDER BY hl.completion_date DESC, hl.created_at DESC");

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int paramIndex = 1;
            ps.setInt(paramIndex++, userId);
            if (startDate != null) {
                ps.setDate(paramIndex++, Date.valueOf(startDate));
            }
            if (endDate != null) {
                ps.setDate(paramIndex++, Date.valueOf(endDate));
            }
            if (categoryId != null && categoryId > 0) {
                ps.setInt(paramIndex++, categoryId);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    HabitLog log = new HabitLog();
                    log.setId(rs.getInt("id"));
                    log.setHabitId(rs.getInt("habit_id"));
                    log.setCompletionDate(rs.getDate("completion_date").toLocalDate());
                    log.setStatus(rs.getString("status"));
                    Timestamp ts = rs.getTimestamp("created_at");
                    if (ts != null) {
                        log.setCreatedAt(ts.toLocalDateTime());
                    }
                    log.setHabitName(rs.getString("habit_name"));
                    log.setCategoryName(rs.getString("category_name"));
                    log.setHabitType(rs.getString("habit_type"));
                    logs.add(log);
                }
            }
        }
        return logs;
    }

    public int countCompletedTodayByUser(int userId, LocalDate today) throws SQLException {
        String sql = "SELECT COUNT(DISTINCT hl.habit_id) " +
                     "FROM habit_logs hl " +
                     "JOIN habits h ON hl.habit_id = h.id " +
                     "WHERE h.user_id = ? AND hl.completion_date = ? AND h.is_active = TRUE";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setDate(2, Date.valueOf(today));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    public int getTotalCompletionsByUser(int userId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM habit_logs hl " +
                     "JOIN habits h ON hl.habit_id = h.id " +
                     "WHERE h.user_id = ?";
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

    public int countCompletionsByUserBetween(int userId, LocalDate start, LocalDate end) throws SQLException {
        String sql = "SELECT COUNT(*) FROM habit_logs hl " +
                     "JOIN habits h ON hl.habit_id = h.id " +
                     "WHERE h.user_id = ? AND hl.completion_date BETWEEN ? AND ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setDate(2, Date.valueOf(start));
            ps.setDate(3, Date.valueOf(end));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    public List<LocalDate> getDistinctCompletionDatesByUser(int userId) throws SQLException {
        List<LocalDate> dates = new ArrayList<>();
        String sql = "SELECT DISTINCT hl.completion_date " +
                     "FROM habit_logs hl " +
                     "JOIN habits h ON hl.habit_id = h.id " +
                     "WHERE h.user_id = ? " +
                     "ORDER BY hl.completion_date DESC";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    dates.add(rs.getDate("completion_date").toLocalDate());
                }
            }
        }
        return dates;
    }

    public Map<String, Integer> getMostConsistentHabit(int userId) throws SQLException {
        String sql = "SELECT h.name, COUNT(hl.id) AS count " +
                     "FROM habit_logs hl " +
                     "JOIN habits h ON hl.habit_id = h.id " +
                     "WHERE h.user_id = ? " +
                     "GROUP BY h.name " +
                     "ORDER BY count DESC LIMIT 1";
        Map<String, Integer> result = new LinkedHashMap<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    result.put(rs.getString("name"), rs.getInt("count"));
                }
            }
        }
        return result;
    }
}
