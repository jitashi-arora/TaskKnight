package com.taskknight.service;

import com.taskknight.dao.ActivityLogDAO;
import com.taskknight.dao.CharacterDAO;
import com.taskknight.dao.QuestDAO;
import com.taskknight.model.CharacterStats;
import com.taskknight.model.Quest;
import com.taskknight.util.SessionManager;

import java.util.List;

/**
 * PenaltyService — checks for overdue quests and
 * applies HP penalties to the character.
 *
 * Called on app startup and can be triggered manually.
 *
 * Penalty rules:
 *   - Each overdue quest reduces HP by 10 * difficulty
 *   - If HP reaches 0: lose 20% of gold, HP resets to 20
 *   - Quest is marked FAILED after penalty applied
 */
public class PenaltyService {

    private final QuestDAO       questDAO;
    private final CharacterDAO   characterDAO;
    private final ActivityLogDAO activityLog;

    public PenaltyService() {
        this.questDAO    = new QuestDAO();
        this.characterDAO = new CharacterDAO();
        this.activityLog  = new ActivityLogDAO();
    }

    public record PenaltyResult(
            int questsFailed,
            int totalHpLost,
            boolean characterDied,
            int goldLost
    ) {}

    // ─────────────────────────────────────────────────────────
    //  CHECK AND APPLY PENALTIES
    // ─────────────────────────────────────────────────────────

    /**
     * Scans all active quests for the current user.
     * Any quest past its deadline gets failed and
     * the character takes HP damage.
     */
    public PenaltyResult checkAndApplyPenalties() {
        CharacterStats stats = SessionManager
                .getInstance().getCurrentCharacter();
        if (stats == null)
            return new PenaltyResult(0, 0, false, 0);

        List<Quest> activeQuests =
                questDAO.findActiveByUserId(stats.getUserId());

        int questsFailed = 0;
        int totalHpLost  = 0;

        for (Quest quest : activeQuests) {
            if (quest.isOverdue()) {
                int hpLoss = 10 * quest.getDifficulty();
                stats.setHp(
                        Math.max(0, stats.getHp() - hpLoss));
                totalHpLost += hpLoss;
                questsFailed++;

                questDAO.markFailed(quest.getId());
                activityLog.log(
                        stats.getUserId(),
                        "PENALTY",
                        "Failed: " + quest.getTitle()
                                + " | HP lost: " + hpLoss);

                System.out.println("[Penalty] Quest failed: "
                        + quest.getTitle()
                        + " | -" + hpLoss + " HP");
            }
        }

        // Check if character died (HP = 0)
        boolean died = false;
        int goldLost = 0;

        if (stats.getHp() <= 0 && questsFailed > 0) {
            died = true;
            // Lose 20% of gold
            goldLost = (int)(stats.getGold() * 0.20);
            stats.setGold(stats.getGold() - goldLost);
            // Revive with 20 HP
            stats.setHp(20);

            activityLog.log(
                    stats.getUserId(),
                    "CHARACTER_DEATH",
                    "Lost " + goldLost + " gold");

            System.out.println("[Penalty] Character died!"
                    + " Lost " + goldLost + " gold."
                    + " Revived at 20 HP.");
        }

        // Refresh avatar state and save
        if (questsFailed > 0) {
            stats.refreshAvatarState();
            characterDAO.update(stats);
        }

        return new PenaltyResult(
                questsFailed, totalHpLost, died, goldLost);
    }
}