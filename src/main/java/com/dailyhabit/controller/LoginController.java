package com.dailyhabit.controller;

import com.dailyhabit.model.User;
import com.dailyhabit.service.AuthService;

import java.util.function.Consumer;

public class LoginController {
    private final AuthService authService;
    private static User currentUser;

    public LoginController() {
        this.authService = new AuthService();
    }

    public LoginController(AuthService authService) {
        this.authService = authService;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static void logout() {
        currentUser = null;
    }

    public void handleLogin(String username, String password, Consumer<User> onSuccess, Consumer<String> onError) {
        new Thread(() -> {
            try {
                User user = authService.login(username, password);
                currentUser = user;
                if (onSuccess != null) {
                    onSuccess.accept(user);
                }
            } catch (Exception e) {
                if (onError != null) {
                    onError.accept(e.getMessage());
                }
            }
        }).start();
    }

    public void handleRegister(String name, String username, String password, Consumer<User> onSuccess, Consumer<String> onError) {
        new Thread(() -> {
            try {
                User user = authService.register(name, username, password);
                currentUser = user;
                if (onSuccess != null) {
                    onSuccess.accept(user);
                }
            } catch (Exception e) {
                if (onError != null) {
                    onError.accept(e.getMessage());
                }
            }
        }).start();
    }
}
