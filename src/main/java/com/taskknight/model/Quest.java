package com.taskknight.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a quest (task) in the system.
 * Maps to the 'quests' table in SQLite.
 */
public class Quest {

    // ── Enums ─────────────────────────────────────────────────

    public enum QuestType {
        STANDARD,   // one-time quest
        DAILY,      // resets every 24 hours
        EPIC        // has subtasks + boss battle
    }

    public enum QuestCategory {
        FITNESS,    // boosts Strength
        STUDY,      // boosts Intelligence
        SELF_CARE,  // boosts Spirit
        OTHER       // general XP only
    }

    public enum QuestStatus {
        ACTIVE,
        COMPLETED,
        FAILED
    }

    // ── Fields ────────────────────────────────────────────────

    private int id;
    private int userId;
    private String title;
    private String description;
    private QuestType type;
    private QuestCategory category;
    private QuestStatus status;
    private int xpReward;
    private int goldReward;
    private int difficulty;         // 1–5, multiplies XP reward
    private LocalDateTime deadline;
    private LocalDateTime completedAt;
    private LocalDateTime lastResetAt;

    // Subtasks — only populated for EPIC quests
    private List<SubTask> subTasks = new ArrayList<>();

    // ── Constructors ──────────────────────────────────────────

    public Quest() {
        this.status     = QuestStatus.ACTIVE;
        this.xpReward   = 50;
        this.goldReward = 10;
        this.difficulty = 1;
    }

    public Quest(int userId, String title, QuestType type,
                 QuestCategory category) {
        this();
        this.userId   = userId;
        this.title    = title;
        this.type     = type;
        this.category = category;
    }

    // ── Derived helpers ───────────────────────────────────────

    /** Actual XP earned = base reward × difficulty multiplier */
    public int getEffectiveXP() {
        return xpReward * difficulty;
    }

    /** Actual gold earned = base reward × difficulty multiplier */
    public int getEffectiveGold() {
        return goldReward * difficulty;
    }

    /** True if all subtasks are completed (for EPIC quests) */
    public boolean allSubTasksDone() {
        return subTasks.stream().allMatch(SubTask::isCompleted);
    }

    /** True if deadline has passed and quest is still ACTIVE */
    public boolean isOverdue() {
        return deadline != null &&
                LocalDateTime.now().isAfter(deadline) &&
                status == QuestStatus.ACTIVE;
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

    public QuestType getType()                   { return type; }
    public void setType(QuestType type)         { this.type = type; }

    public QuestCategory getCategory()           { return category; }
    public void setCategory(QuestCategory c)    { this.category = c; }

    public QuestStatus getStatus()               { return status; }
    public void setStatus(QuestStatus status)   { this.status = status; }

    public int getXpReward()                     { return xpReward; }
    public void setXpReward(int xp)             { this.xpReward = xp; }

    public int getGoldReward()                   { return goldReward; }
    public void setGoldReward(int g)            { this.goldReward = g; }

    public int getDifficulty()                   { return difficulty; }
    public void setDifficulty(int d)            { this.difficulty = d; }

    public LocalDateTime getDeadline()           { return deadline; }
    public void setDeadline(LocalDateTime d)    { this.deadline = d; }

    public LocalDateTime getCompletedAt()        { return completedAt; }
    public void setCompletedAt(LocalDateTime d) { this.completedAt = d; }

    public LocalDateTime getLastResetAt()        { return lastResetAt; }
    public void setLastResetAt(LocalDateTime d) { this.lastResetAt = d; }

    public List<SubTask> getSubTasks()           { return subTasks; }
    public void setSubTasks(List<SubTask> s)    { this.subTasks = s; }

    @Override
    public String toString() {
        return "Quest{id=" + id + ", title='" + title +
                "', type=" + type + ", status=" + status + "}";
    }
}