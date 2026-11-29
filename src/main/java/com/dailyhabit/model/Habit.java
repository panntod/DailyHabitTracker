package com.dailyhabit.model;

import java.time.LocalDateTime;

/**
 * Abstract class induk untuk semua jenis habit (pilar OOP: Abstraction).
 * Subclass wajib mengimplementasikan getProgress() dan getHabitType().
 */
public abstract class Habit {
    private int idHabit;
    private int userId;
    private String namaHabit;
    private String deskripsi;
    private Category category;
    private int target;
    private LocalDateTime createdAt;
    private boolean active = true;

    // state progres, diisi oleh HabitController
    private int completedCount;
    private boolean completedToday;

    protected Habit(int userId, String namaHabit, String deskripsi, Category category, int target) {
        this.userId = userId;
        this.namaHabit = namaHabit;
        this.deskripsi = deskripsi;
        this.category = category;
        this.target = target;
    }

    // ---- method abstract: dipolimorfiskan oleh subclass ----
    public abstract double getProgress();
    public abstract String getHabitType();

    // ---- getter & setter (Encapsulation) ----
    public int getIdHabit() { return idHabit; }
    public void setIdHabit(int idHabit) { this.idHabit = idHabit; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getNamaHabit() { return namaHabit; }
    public void setNamaHabit(String namaHabit) { this.namaHabit = namaHabit; }
    public String getDeskripsi() { return deskripsi; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }
    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }
    public int getTarget() { return target; }
    public void setTarget(int target) { this.target = target; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public int getCompletedCount() { return completedCount; }
    public void setCompletedCount(int completedCount) { this.completedCount = completedCount; }
    public boolean isCompletedToday() { return completedToday; }
    public void setCompletedToday(boolean completedToday) { this.completedToday = completedToday; }
}
