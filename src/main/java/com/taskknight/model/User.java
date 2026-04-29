package com.taskknight.model;

import java.time.LocalDateTime;

/**
 * Represents a registered user account.
 * Maps directly to the 'users' table in SQLite.
 */
public class User {
    private String avatarPath;

    public String getAvatarPath() { return avatarPath; }
    public void setAvatarPath(String path) { this.avatarPath = path; }
    private int id;
    private String username;
    private String passwordHash;
    private String salt;
    private LocalDateTime createdAt;
    private int currentStreak;
    private String lastLoginDate; // Stored as "YYYY-MM-DD"

    // Add these Getters and Setters
    public int getCurrentStreak() { return currentStreak; }
    public void setCurrentStreak(int s) { this.currentStreak = s; }

    public String getLastLoginDate() { return lastLoginDate; }
    public void setLastLoginDate(String d) { this.lastLoginDate = d; }
    // ── Constructors ──────────────────────────────────────────

    public User() {}

    public User(String username, String passwordHash, String salt) {
        this.username     = username;
        this.passwordHash = passwordHash;
        this.salt         = salt;
    }

    // ── Getters & Setters ─────────────────────────────────────

    public int getId()                       { return id; }
    public void setId(int id)               { this.id = id; }

    public String getUsername()              { return username; }
    public void setUsername(String u)       { this.username = u; }

    public String getPasswordHash()          { return passwordHash; }
    public void setPasswordHash(String h)   { this.passwordHash = h; }

    public String getSalt()                  { return salt; }
    public void setSalt(String s)           { this.salt = s; }

    public LocalDateTime getCreatedAt()      { return createdAt; }
    public void setCreatedAt(LocalDateTime t){ this.createdAt = t; }

    @Override
    public String toString() {
        return "User{id=" + id + ", username='" + username + "'}";
    }
}