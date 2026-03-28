package com.taskknight.model;

/**
 * Represents a subtask belonging to an EPIC quest.
 * Maps to the 'subtasks' table in SQLite.
 */
public class SubTask {

    private int id;
    private int questId;
    private String title;
    private boolean completed;
    private int orderIndex;

    // ── Constructors ──────────────────────────────────────────

    public SubTask() {}

    public SubTask(int questId, String title, int orderIndex) {
        this.questId    = questId;
        this.title      = title;
        this.orderIndex = orderIndex;
        this.completed  = false;
    }

    // ── Getters & Setters ─────────────────────────────────────

    public int getId()                        { return id; }
    public void setId(int id)                { this.id = id; }

    public int getQuestId()                   { return questId; }
    public void setQuestId(int questId)      { this.questId = questId; }

    public String getTitle()                  { return title; }
    public void setTitle(String title)       { this.title = title; }

    public boolean isCompleted()              { return completed; }
    public void setCompleted(boolean c)      { this.completed = c; }

    public int getOrderIndex()                { return orderIndex; }
    public void setOrderIndex(int i)         { this.orderIndex = i; }

    @Override
    public String toString() {
        return "SubTask{id=" + id + ", title='" + title +
                "', done=" + completed + "}";
    }
}