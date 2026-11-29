package com.dailyhabit.controller;

import com.dailyhabit.model.User;
import com.dailyhabit.repository.UserRepository;

/**
 * Registrasi, login, logout, dan penyimpan user yang sedang login.
 * Dipakai oleh LoginFrame dan RegisterFrame.
 */
public class AuthController {
    private final UserRepository users = new UserRepository();
    private User currentUser;

    public User register(String name, String username, String password) {
        // TODO:
        //  1. validasi input pakai ValidationUtils (nama, username, password)
        //  2. cek username belum dipakai: users.existsByUsername(username)
        //  3. hash password: BCrypt.hashpw(password, BCrypt.gensalt(12))
        //  4. simpan: users.insert(new User(name, username, hash))
        throw new UnsupportedOperationException("TODO");
    }

    public User login(String username, String password) {
        // TODO (jalankan di SwingWorker agar UI tidak freeze):
        //  1. cari user: users.findByUsername(username)
        //  2. cocokkan password: BCrypt.checkpw(password, user.getPasswordHash())
        //  3. simpan ke currentUser, lalu kembalikan
        throw new UnsupportedOperationException("TODO");
    }

    public void logout() { currentUser = null; }

    public User getCurrentUser() { return currentUser; }
}
