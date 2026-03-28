package com.taskknight.model;

import java.time.LocalDateTime;

/**
 * Represents a registered user account.
 * Maps directly to the 'users' table in SQLite.
 */
public class User {

    private int id;
    private String username;
    private String passwordHash;
    private String salt;
    private LocalDateTime createdAt;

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