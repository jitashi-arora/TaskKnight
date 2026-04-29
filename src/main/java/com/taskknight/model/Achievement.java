package com.taskknight.model;

import java.time.LocalDateTime;

public class Achievement {
    private int id;
    private int userId;
    private String achievementKey; // e.g. "FIRST_QUEST", "LEVEL_5"
    private LocalDateTime earnedAt;

    public Achievement() {}

    public Achievement(int userId, String achievementKey) {
        this.userId = userId;
        this.achievementKey = achievementKey;
    }

    // Getters
    public int getId() { return id; }
    public String getAchievementKey() { return achievementKey; }
    public LocalDateTime getEarnedAt() { return earnedAt; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setUserId(int userId) { this.userId = userId; }
    public void setAchievementKey(String key) { this.achievementKey = key; }
    public void setEarnedAt(LocalDateTime time) { this.earnedAt = time; }
}