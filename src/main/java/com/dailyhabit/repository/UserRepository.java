package com.dailyhabit.repository;

import com.dailyhabit.model.User;

import java.util.Optional;

/** Akses data tabel users. */
public class UserRepository {

    public Optional<User> findByUsername(String username) {
        // TODO: SELECT * FROM users WHERE username = ?
        throw new UnsupportedOperationException("TODO");
    }

    public boolean existsByUsername(String username) {
        // TODO: SELECT 1 FROM users WHERE username = ?
        throw new UnsupportedOperationException("TODO");
    }

    public User insert(User user) {
        // TODO: INSERT INTO users (name, username, password_hash) VALUES (?, ?, ?) RETURNING id
        throw new UnsupportedOperationException("TODO");
    }
}
