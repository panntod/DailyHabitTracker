package com.dailyhabit.repository;

import com.dailyhabit.config.Database;
import com.dailyhabit.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Optional;

/** Akses data tabel users. */
public class UserRepository {

    public Optional<User> findByUsername(String username) {
        String sql = "SELECT id, name, username, password_hash, created_at FROM users WHERE username = ?";
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return Optional.empty();
                Timestamp ts = rs.getTimestamp("created_at");
                return Optional.of(new User(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("username"),
                        rs.getString("password_hash"),
                        ts == null ? null : ts.toLocalDateTime()));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal membaca data user: " + e.getMessage(), e);
        }
    }

    public boolean existsByUsername(String username) {
        String sql = "SELECT 1 FROM users WHERE username = ?";
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memeriksa username: " + e.getMessage(), e);
        }
    }

    public User insert(User user) {
        String sql = "INSERT INTO users (name, username, password_hash) VALUES (?, ?, ?) RETURNING id";
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, user.getName());
            ps.setString(2, user.getUsername());
            ps.setString(3, user.getPasswordHash());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) user.setId(rs.getInt(1));
            }
            return user;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menyimpan user: " + e.getMessage(), e);
        }
    }
}
