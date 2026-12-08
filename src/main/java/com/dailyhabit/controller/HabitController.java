package com.dailyhabit.controller;

import com.dailyhabit.model.Category;
import com.dailyhabit.model.Habit;
import com.dailyhabit.model.HabitLog;
import com.dailyhabit.model.User;
import com.dailyhabit.service.HabitService;

import javax.swing.*;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Consumer;

public class HabitController {
    private final HabitService habitService;

    public HabitController() {
        this.habitService = new HabitService();
    }

    public HabitController(HabitService habitService) {
        this.habitService = habitService;
    }

    public void loadHabits(boolean activeOnly, Consumer<List<Habit>> onSuccess, Consumer<String> onError) {
        User user = LoginController.getCurrentUser();
        if (user == null) {
            onError.accept("Pengguna belum login.");
            return;
        }

        SwingWorker<List<Habit>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Habit> doInBackground() throws Exception {
                return habitService.getHabitsByUser(user.getId(), activeOnly);
            }

            @Override
            protected void done() {
                try {
                    List<Habit> list = get();
                    onSuccess.accept(list);
                } catch (Exception e) {
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    onError.accept(cause.getMessage());
                }
            }
        };
        worker.execute();
    }

    public void searchHabits(String keyword, Consumer<List<Habit>> onSuccess, Consumer<String> onError) {
        User user = LoginController.getCurrentUser();
        if (user == null) {
            onError.accept("Pengguna belum login.");
            return;
        }

        SwingWorker<List<Habit>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Habit> doInBackground() throws Exception {
                return habitService.searchHabits(user.getId(), keyword);
            }

            @Override
            protected void done() {
                try {
                    List<Habit> list = get();
                    onSuccess.accept(list);
                } catch (Exception e) {
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    onError.accept(cause.getMessage());
                }
            }
        };
        worker.execute();
    }

    public void createHabit(String name, String description, int categoryId, String habitType, int target,
                            Runnable onSuccess, Consumer<String> onError) {
        createHabit(name, description, categoryId, habitType, target, null, onSuccess, onError);
    }

    public void createHabit(String name, String description, int categoryId, String habitType, int target,
                            List<String> jadwalWaktu, Runnable onSuccess, Consumer<String> onError) {
        User user = LoginController.getCurrentUser();
        if (user == null) {
            onError.accept("Pengguna belum login.");
            return;
        }

        SwingWorker<Habit, Void> worker = new SwingWorker<>() {
            @Override
            protected Habit doInBackground() throws Exception {
                return habitService.createHabit(user.getId(), name, description, categoryId, habitType, target, jadwalWaktu);
            }

            @Override
            protected void done() {
                try {
                    get();
                    onSuccess.run();
                } catch (Exception e) {
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    onError.accept(cause.getMessage());
                }
            }
        };
        worker.execute();
    }

    public void updateHabit(Habit habit, Runnable onSuccess, Consumer<String> onError) {
        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                return habitService.updateHabit(habit);
            }

            @Override
            protected void done() {
                try {
                    boolean ok = get();
                    if (ok) {
                        onSuccess.run();
                    } else {
                        onError.accept("Gagal memperbarui habit.");
                    }
                } catch (Exception e) {
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    onError.accept(cause.getMessage());
                }
            }
        };
        worker.execute();
    }

    public void deleteHabit(int habitId, Runnable onSuccess, Consumer<String> onError) {
        User user = LoginController.getCurrentUser();
        if (user == null) {
            onError.accept("Pengguna belum login.");
            return;
        }

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                return habitService.deleteHabit(habitId, user.getId());
            }

            @Override
            protected void done() {
                try {
                    boolean ok = get();
                    if (ok) {
                        onSuccess.run();
                    } else {
                        onError.accept("Gagal menghapus habit.");
                    }
                } catch (Exception e) {
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    onError.accept(cause.getMessage());
                }
            }
        };
        worker.execute();
    }

    public void completeHabit(int habitId, LocalDate date, Runnable onSuccess, Consumer<String> onError) {
        User user = LoginController.getCurrentUser();
        if (user == null) {
            onError.accept("Pengguna belum login.");
            return;
        }

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                return habitService.completeHabit(habitId, user.getId(), date);
            }

            @Override
            protected void done() {
                try {
                    get();
                    onSuccess.run();
                } catch (Exception e) {
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    onError.accept(cause.getMessage());
                }
            }
        };
        worker.execute();
    }

    public void undoCompletion(int habitId, LocalDate date, Runnable onSuccess, Consumer<String> onError) {
        User user = LoginController.getCurrentUser();
        if (user == null) {
            onError.accept("Pengguna belum login.");
            return;
        }

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                return habitService.undoCompletion(habitId, user.getId(), date);
            }

            @Override
            protected void done() {
                try {
                    if (get()) {
                        onSuccess.run();
                    } else {
                        onError.accept("Tidak ada penyelesaian hari ini yang bisa dibatalkan.");
                    }
                } catch (Exception e) {
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    onError.accept(cause.getMessage());
                }
            }
        };
        worker.execute();
    }

    public void loadCategories(Consumer<List<Category>> onSuccess, Consumer<String> onError) {
        SwingWorker<List<Category>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Category> doInBackground() throws Exception {
                return habitService.getAllCategories();
            }

            @Override
            protected void done() {
                try {
                    onSuccess.accept(get());
                } catch (Exception e) {
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    onError.accept(cause.getMessage());
                }
            }
        };
        worker.execute();
    }

    public void loadHistory(LocalDate start, LocalDate end, Integer categoryId,
                            Consumer<List<HabitLog>> onSuccess, Consumer<String> onError) {
        User user = LoginController.getCurrentUser();
        if (user == null) {
            onError.accept("Pengguna belum login.");
            return;
        }

        SwingWorker<List<HabitLog>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<HabitLog> doInBackground() throws Exception {
                return habitService.getHistoryLogs(user.getId(), start, end, categoryId);
            }

            @Override
            protected void done() {
                try {
                    onSuccess.accept(get());
                } catch (Exception e) {
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    onError.accept(cause.getMessage());
                }
            }
        };
        worker.execute();
    }
}
