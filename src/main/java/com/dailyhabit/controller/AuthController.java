package com.dailyhabit.controller;

import com.dailyhabit.model.User;
import com.dailyhabit.repository.UserRepository;
import com.dailyhabit.util.ValidationUtils;
import org.mindrot.jbcrypt.BCrypt;

/**
 * Registrasi, login, logout, dan penyimpan user yang sedang login.
 * Dipakai oleh LoginFrame dan RegisterFrame.
 * Semua kegagalan dilempar sebagai IllegalArgumentException (pesan aman ditampilkan ke user).
 */
public class AuthController {
    private final UserRepository users = new UserRepository();
    private User currentUser;

    public User register(String name, String username, String password) {
        String cleanName = ValidationUtils.requireLength(name, 2, 100, "Nama");
        String cleanUsername = ValidationUtils.requireUsername(username);
        String cleanPassword = ValidationUtils.requireLength(password, 6, 50, "Password");

        if (users.existsByUsername(cleanUsername))
            throw new IllegalArgumentException("Username sudah dipakai");

        String hash = BCrypt.hashpw(cleanPassword, BCrypt.gensalt(12));
        return users.insert(new User(cleanName, cleanUsername, hash));
    }

    public User login(String username, String password) {
        String cleanUsername = ValidationUtils.requireNotBlank(username, "Username");
        ValidationUtils.requireNotBlank(password, "Password");

        // pesan sengaja sama untuk username salah / password salah
        User user = users.findByUsername(cleanUsername)
                .orElseThrow(() -> new IllegalArgumentException("Username atau password salah"));
        if (!BCrypt.checkpw(password, user.getPasswordHash()))
            throw new IllegalArgumentException("Username atau password salah");

        currentUser = user;
        return user;
    }

    public void logout() { currentUser = null; }

    public User getCurrentUser() { return currentUser; }
}
