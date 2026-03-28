package com.taskknight.model;

/**
 * Represents the RPG character stats for a user.
 * Maps to the 'characters' table in SQLite.
 *
 * avatarState drives the visual appearance:
 *   HEALTHY  — HP > 80%
 *   TIRED    — HP between 30% and 80%
 *   CRITICAL — HP < 30%
 */
public class CharacterStats {

    // Avatar visual states
    public enum AvatarState {
        HEALTHY, TIRED, CRITICAL
    }

    private int id;
    private int userId;
    private int level;
    private int currentXP;
    private int xpToNext;
    private int hp;
    private int maxHp;
    private int gold;
    private int strength;        // boosted by FITNESS quests
    private int intelligence;    // boosted by STUDY quests
    private int spirit;          // boosted by SELF_CARE quests
    private AvatarState avatarState;

    // ── Constructors ──────────────────────────────────────────

    public CharacterStats() {
        // Default new character values
        this.level        = 1;
        this.currentXP    = 0;
        this.xpToNext     = 100;
        this.hp           = 100;
        this.maxHp        = 100;
        this.gold         = 0;
        this.strength     = 5;
        this.intelligence = 5;
        this.spirit       = 5;
        this.avatarState  = AvatarState.HEALTHY;
    }

    // ── Derived helpers ───────────────────────────────────────

    /** Returns HP as a 0.0–1.0 percentage */
    public double getHpPercent() {
        return (double) hp / maxHp;
    }

    /** Recalculates and sets avatarState based on current HP */
    public void refreshAvatarState() {
        double pct = getHpPercent();
        if (pct > 0.80)      avatarState = AvatarState.HEALTHY;
        else if (pct > 0.30) avatarState = AvatarState.TIRED;
        else                 avatarState = AvatarState.CRITICAL;
    }

    /** Returns XP progress as 0.0–1.0 for progress bar */
    public double getXpPercent() {
        return (double) currentXP / xpToNext;
    }

    // ── Getters & Setters ─────────────────────────────────────

    public int getId()                          { return id; }
    public void setId(int id)                  { this.id = id; }

    public int getUserId()                      { return userId; }
    public void setUserId(int userId)          { this.userId = userId; }

    public int getLevel()                       { return level; }
    public void setLevel(int level)            { this.level = level; }

    public int getCurrentXP()                   { return currentXP; }
    public void setCurrentXP(int xp)           { this.currentXP = xp; }

    public int getXpToNext()                    { return xpToNext; }
    public void setXpToNext(int xpToNext)      { this.xpToNext = xpToNext; }

    public int getHp()                          { return hp; }
    public void setHp(int hp)                  { this.hp = hp; }

    public int getMaxHp()                       { return maxHp; }
    public void setMaxHp(int maxHp)            { this.maxHp = maxHp; }

    public int getGold()                        { return gold; }
    public void setGold(int gold)              { this.gold = gold; }

    public int getStrength()                    { return strength; }
    public void setStrength(int s)             { this.strength = s; }

    public int getIntelligence()                { return intelligence; }
    public void setIntelligence(int i)         { this.intelligence = i; }

    public int getSpirit()                      { return spirit; }
    public void setSpirit(int s)               { this.spirit = s; }

    public AvatarState getAvatarState()         { return avatarState; }
    public void setAvatarState(AvatarState s)  { this.avatarState = s; }

    @Override
    public String toString() {
        return "CharacterStats{level=" + level +
                ", hp=" + hp + "/" + maxHp +
                ", xp=" + currentXP + "/" + xpToNext +
                ", gold=" + gold + "}";
    }
}