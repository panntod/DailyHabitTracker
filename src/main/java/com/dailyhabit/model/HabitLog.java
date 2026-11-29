package com.dailyhabit.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Represents a record of habit completion.
 */
public class HabitLog {
    private int id;
    private int habitId;
    private LocalDate completionDate;
    private String status;
    private LocalDateTime createdAt;

    // Additional display fields for views and history reports
    private String habitName;
    private String categoryName;
    private String habitType;

    public HabitLog() {
        this.status = "COMPLETED";
        this.createdAt = LocalDateTime.now();
    }

    public HabitLog(int id, int habitId, LocalDate completionDate, String status, LocalDateTime createdAt) {
        this.id = id;
        this.habitId = habitId;
        this.completionDate = completionDate;
        this.status = status;
        this.createdAt = createdAt;
    }

    public HabitLog(int habitId, LocalDate completionDate, String status) {
        this.habitId = habitId;
        this.completionDate = completionDate;
        this.status = status != null ? status : "COMPLETED";
        this.createdAt = LocalDateTime.now();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getHabitId() {
        return habitId;
    }

    public void setHabitId(int habitId) {
        this.habitId = habitId;
    }

    public LocalDate getCompletionDate() {
        return completionDate;
    }

    public void setCompletionDate(LocalDate completionDate) {
        this.completionDate = completionDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getHabitName() {
        return habitName;
    }

    public void setHabitName(String habitName) {
        this.habitName = habitName;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getHabitType() {
        return habitType;
    }

    public void setHabitType(String habitType) {
        this.habitType = habitType;
    }

    @Override
    public String toString() {
        return "HabitLog{" +
                "id=" + id +
                ", habitId=" + habitId +
                ", date=" + completionDate +
                ", status='" + status + '\'' +
                '}';
    }
}
