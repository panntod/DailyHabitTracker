package com.dailyhabit.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Log penyelesaian habit pada satu tanggal. */
public class HabitLog {
    private int id;
    private int habitId;
    private LocalDate completionDate;
    private String status;
    private LocalDateTime createdAt;

    // data hasil JOIN untuk tabel History (tidak disimpan di habit_logs)
    private String habitName;
    private String categoryName;
    private String habitType;

    public HabitLog(int habitId, LocalDate completionDate, String status) {
        this.habitId = habitId;
        this.completionDate = completionDate;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getHabitId() { return habitId; }
    public void setHabitId(int habitId) { this.habitId = habitId; }
    public LocalDate getCompletionDate() { return completionDate; }
    public void setCompletionDate(LocalDate completionDate) { this.completionDate = completionDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public String getHabitName() { return habitName; }
    public void setHabitName(String habitName) { this.habitName = habitName; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public String getHabitType() { return habitType; }
    public void setHabitType(String habitType) { this.habitType = habitType; }
}
