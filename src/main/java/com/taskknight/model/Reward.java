package com.taskknight.model;

import java.time.LocalDateTime;

/**
 * Represents a Tavern reward the user can redeem with gold.
 * Maps to the 'rewards' table in SQLite.
 */
public class Reward {

    private int id;
    private int userId;
    private String title;
    private String description;
    private int goldCost;
    private boolean redeemed;
    private LocalDateTime redeemedAt;

    // ── Constructors ──────────────────────────────────────────

    public Reward() {
        this.goldCost = 50;
        this.redeemed = false;
    }

    public Reward(int userId, String title,
                  String description, int goldCost) {
        this();
        this.userId      = userId;
        this.title       = title;
        this.description = description;
        this.goldCost    = goldCost;
    }

    // ── Getters & Setters ─────────────────────────────────────

    public int getId()                           { return id; }
    public void setId(int id)                   { this.id = id; }

    public int getUserId()                       { return userId; }
    public void setUserId(int userId)           { this.userId = userId; }

    public String getTitle()                     { return title; }
    public void setTitle(String title)          { this.title = title; }

    public String getDescription()               { return description; }
    public void setDescription(String d)        { this.description = d; }

    public int getGoldCost()                     { return goldCost; }
    public void setGoldCost(int g)              { this.goldCost = g; }

    public boolean isRedeemed()                  { return redeemed; }
    public void setRedeemed(boolean r)          { this.redeemed = r; }

    public LocalDateTime getRedeemedAt()         { return redeemedAt; }
    public void setRedeemedAt(LocalDateTime t)  { this.redeemedAt = t; }

    @Override
    public String toString() {
        return "Reward{title='" + title +
                "', cost=" + goldCost +
                ", redeemed=" + redeemed + "}";
    }
}
