package com.dailyhabit.service;

import com.dailyhabit.model.User;
import com.dailyhabit.repository.UserRepository;
import com.dailyhabit.util.ValidationUtils;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.SQLException;

public class AuthService {
    private final UserRepository userRepository;

    public AuthService() {
        this.userRepository = new UserRepository();
    }

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User register(String name, String username, String password) throws Exception {
        ValidationUtils.requireNotBlank(name, "Nama");
        ValidationUtils.requireNotBlank(username, "Username");
        ValidationUtils.requireNotBlank(password, "Password");
        ValidationUtils.requireMinLength(username, 3, "Username");
        ValidationUtils.requireMinLength(password, 6, "Password");

        username = username.trim().toLowerCase();

        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username '" + username + "' sudah digunakan. Silakan pilih username lain.");
        }

        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt(12));
        User user = new User(name.trim(), username, hashedPassword);

        User savedUser = userRepository.save(user);
        if (savedUser == null) {
            throw new SQLException("Gagal mendaftarkan pengguna baru.");
        }
        return savedUser;
    }

    public User login(String username, String password) throws Exception {
        ValidationUtils.requireNotBlank(username, "Username");
        ValidationUtils.requireNotBlank(password, "Password");

        User user = userRepository.findByUsername(username.trim());
        if (user == null) {
            throw new IllegalArgumentException("Username atau password salah.");
        }

        if (!BCrypt.checkpw(password, user.getPasswordHash())) {
            throw new IllegalArgumentException("Username atau password salah.");
        }

        return user;
    }
}
