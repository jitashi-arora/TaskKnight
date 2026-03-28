package com.taskknight.service;

import com.taskknight.dao.ActivityLogDAO;
import com.taskknight.dao.CharacterDAO;
import com.taskknight.dao.QuestDAO;
import com.taskknight.model.CharacterStats;
import com.taskknight.model.Quest;
import com.taskknight.model.Quest.QuestCategory;
import com.taskknight.util.SessionManager;

import java.util.List;

/**
 * QuestService — all business logic for quests.
 */
public class QuestService {

    private final QuestDAO       questDAO;
    private final CharacterDAO   characterDAO;
    private final ActivityLogDAO activityLog;

    public QuestService() {
        this.questDAO    = new QuestDAO();
        this.characterDAO = new CharacterDAO();
        this.activityLog  = new ActivityLogDAO();
    }

    // ── Extended result that carries level-up info ────────────
    public record QuestResult(
            boolean success,
            String message,
            boolean leveledUp,
            int newLevel,
            int xpGained,
            int goldGained
    ) {
        // Convenience constructor for failures
        public QuestResult(boolean success, String message) {
            this(success, message, false, 0, 0, 0);
        }
    }

    // ─────────────────────────────────────────────────────────
    //  CREATE QUEST
    // ─────────────────────────────────────────────────────────

    public QuestResult createQuest(Quest quest) {
        if (quest.getTitle() == null
                || quest.getTitle().isBlank())
            return new QuestResult(false,
                    "Quest title cannot be empty.");

        if (quest.getDifficulty() < 1
                || quest.getDifficulty() > 5)
            quest.setDifficulty(1);

        quest.setXpReward(50 * quest.getDifficulty());
        quest.setGoldReward(10 * quest.getDifficulty());

        int id = questDAO.insert(quest);
        if (id == -1)
            return new QuestResult(false,
                    "Failed to save quest.");

        int userId = SessionManager.getInstance()
                .getCurrentUser().getId();
        activityLog.log(userId, "QUEST_CREATED",
                "Created: " + quest.getTitle());

        System.out.println("[Quest] Created: "
                + quest.getTitle());
        return new QuestResult(true,
                "Quest created: " + quest.getTitle());
    }

    // ─────────────────────────────────────────────────────────
    //  COMPLETE QUEST
    // ─────────────────────────────────────────────────────────

    public QuestResult completeQuest(int questId) {
        CharacterStats stats =
                SessionManager.getInstance().getCurrentCharacter();
        if (stats == null)
            return new QuestResult(false, "No active session.");

        List<Quest> active =
                questDAO.findActiveByUserId(stats.getUserId());
        Quest quest = active.stream()
                .filter(q -> q.getId() == questId)
                .findFirst().orElse(null);

        if (quest == null)
            return new QuestResult(false, "Quest not found.");

        questDAO.markCompleted(questId);

        int xpGained   = quest.getEffectiveXP();
        int goldGained = quest.getEffectiveGold();
        int prevLevel  = stats.getLevel();

        stats.setCurrentXP(stats.getCurrentXP() + xpGained);
        stats.setGold(stats.getGold() + goldGained);

        applyStatBonus(stats, quest.getCategory(),
                quest.getDifficulty());

        // Level up loop
        boolean leveledUp = false;
        while (stats.getCurrentXP() >= stats.getXpToNext()) {
            stats.setCurrentXP(
                    stats.getCurrentXP() - stats.getXpToNext());
            stats.setLevel(stats.getLevel() + 1);
            stats.setXpToNext(
                    (int)(stats.getXpToNext() * 1.2));
            stats.setHp(stats.getMaxHp());
            leveledUp = true;

            activityLog.log(stats.getUserId(), "LEVEL_UP",
                    "Reached level " + stats.getLevel());
            System.out.println("[Quest] LEVEL UP -> "
                    + stats.getLevel());
        }

        stats.refreshAvatarState();
        characterDAO.update(stats);

        // Log the quest completion
        activityLog.log(stats.getUserId(), "QUEST_COMPLETE",
                quest.getTitle() + " | XP: " + xpGained
                        + " | Gold: " + goldGained);

        String msg = "+" + xpGained + " XP  +"
                + goldGained + " Gold";
        if (leveledUp) msg += "  LEVEL UP! -> "
                + stats.getLevel();

        return new QuestResult(true, msg, leveledUp,
                stats.getLevel(), xpGained, goldGained);
    }

    // ─────────────────────────────────────────────────────────
    //  DELETE QUEST
    // ─────────────────────────────────────────────────────────

    public QuestResult deleteQuest(int questId) {
        boolean ok = questDAO.delete(questId);
        return ok
                ? new QuestResult(true, "Quest removed.")
                : new QuestResult(false, "Could not remove quest.");
    }

    // ─────────────────────────────────────────────────────────
    //  GET QUESTS
    // ─────────────────────────────────────────────────────────

    public List<Quest> getActiveQuests(int userId) {
        return questDAO.findActiveByUserId(userId);
    }

    public List<Quest> getAllQuests(int userId) {
        return questDAO.findAllByUserId(userId);
    }

    // ─────────────────────────────────────────────────────────
    //  DAILY RESET
    // ─────────────────────────────────────────────────────────

    public void processDailyResets(int userId) {
        var dailies = questDAO.findDailyByUserId(userId);
        var now = java.time.LocalDateTime.now();
        for (Quest q : dailies) {
            if (q.getStatus() == Quest.QuestStatus.COMPLETED
                    && q.getCompletedAt() != null
                    && q.getCompletedAt().plusHours(24)
                    .isBefore(now)) {
                questDAO.resetDaily(q.getId());
                System.out.println("[Quest] Daily reset: "
                        + q.getTitle());
            }
        }
    }

    // ─────────────────────────────────────────────────────────
    //  PRIVATE HELPERS
    // ─────────────────────────────────────────────────────────

    private void applyStatBonus(CharacterStats stats,
                                QuestCategory category,
                                int difficulty) {
        int bonus = difficulty;
        switch (category) {
            case FITNESS   ->
                    stats.setStrength(
                            stats.getStrength() + bonus);
            case STUDY     ->
                    stats.setIntelligence(
                            stats.getIntelligence() + bonus);
            case SELF_CARE ->
                    stats.setSpirit(
                            stats.getSpirit() + bonus);
            case OTHER     -> {}
        }
    }
}