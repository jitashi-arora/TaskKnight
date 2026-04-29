package com.taskknight.service;

import com.taskknight.dao.AchievementDAO;
import com.taskknight.model.CharacterStats;
import com.taskknight.model.Quest;
import java.util.List;

/**
 * AchievementService — The logic that detects milestones.
 */
public class AchievementService {

    private final AchievementDAO achievementDAO = new AchievementDAO();

    /**
     * Called after quest completion to see if any new badges were earned.
     */
    public void checkMilestones(int userId, CharacterStats stats, List<Quest> allQuests) {

        // 1. Badge: FIRST_QUEST (Check if at least one quest is completed)
        boolean hasFinishedAQuest = allQuests.stream()
                .anyMatch(q -> q.getStatus() == Quest.QuestStatus.COMPLETED);
        if (hasFinishedAQuest) {
            achievementDAO.insert(userId, "FIRST_QUEST");
        }

        // 2. Badge: LEVEL_5
        if (stats.getLevel() >= 5) {
            achievementDAO.insert(userId, "LEVEL_5");
        }

        // 3. Badge: WEALTHY (Earned 100 Gold total)
        if (stats.getGold() >= 100) {
            achievementDAO.insert(userId, "GOLD_100");
        }

        // 4. Badge: WARRIOR (Strength reached 15)
        if (stats.getStrength() >= 15) {
            achievementDAO.insert(userId, "STR_15");
        }
    }
}