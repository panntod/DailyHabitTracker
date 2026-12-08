package com.dailyhabit.model;

import java.time.LocalDateTime;

/**
 * Abstract parent class representing a generic habit.
 * Demonstrates OOP:
 * - Abstraction: Defines contract for all habit types.
 * - Encapsulation: Protected/private attributes with getters and setters.
 */
public abstract class Habit {
    private int idHabit;
    private int userId;
    private String namaHabit;
    private String deskripsi;
    private Category category;
    private int target;
    private LocalDateTime createdAt;
    private boolean active;

    // Runtime state for progress calculation
    private int completedCount;
    private boolean completedToday;
    private int todayCount;   // jumlah penyelesaian yang tercatat hari ini (dasar tombol Batalkan)

    public Habit() {
        this.active = true;
        this.createdAt = LocalDateTime.now();
    }

    public Habit(int idHabit, int userId, String namaHabit, String deskripsi,
                 Category category, int target, LocalDateTime createdAt, boolean active) {
        this.idHabit = idHabit;
        this.userId = userId;
        this.namaHabit = namaHabit;
        this.deskripsi = deskripsi;
        this.category = category;
        this.target = target;
        this.createdAt = createdAt;
        this.active = active;
    }

    public Habit(int userId, String namaHabit, String deskripsi, Category category, int target) {
        this.userId = userId;
        this.namaHabit = namaHabit;
        this.deskripsi = deskripsi;
        this.category = category;
        this.target = target;
        this.createdAt = LocalDateTime.now();
        this.active = true;
    }

    // Abstract methods to be implemented polymorphically by subclasses
    public abstract double getProgress();
    public abstract String getHabitType();

    // Getters and Setters (Encapsulation)
    public int getIdHabit() {
        return idHabit;
    }

    public void setIdHabit(int idHabit) {
        this.idHabit = idHabit;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getNamaHabit() {
        return namaHabit;
    }

    public void setNamaHabit(String namaHabit) {
        this.namaHabit = namaHabit;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public int getTarget() {
        return target;
    }

    public void setTarget(int target) {
        this.target = target;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public int getCompletedCount() {
        return completedCount;
    }

    public void setCompletedCount(int completedCount) {
        this.completedCount = completedCount;
    }

    public boolean isCompletedToday() {
        return completedToday;
    }

    public void setCompletedToday(boolean completedToday) {
        this.completedToday = completedToday;
    }

    public int getTodayCount() {
        return todayCount;
    }

    public void setTodayCount(int todayCount) {
        this.todayCount = todayCount;
    }

    @Override
    public String toString() {
        return namaHabit + " (" + getHabitType() + ")";
    }
}
