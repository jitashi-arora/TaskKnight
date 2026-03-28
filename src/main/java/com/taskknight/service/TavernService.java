package com.taskknight.service;

import com.taskknight.dao.ActivityLogDAO;
import com.taskknight.dao.CharacterDAO;
import com.taskknight.dao.RewardDAO;
import com.taskknight.model.CharacterStats;
import com.taskknight.model.Reward;
import com.taskknight.util.SessionManager;

import java.util.List;

/**
 * TavernService — manages the gold economy and
 * reward redemption system.
 *
 * Players spend gold earned from quests to redeem
 * real-life rewards they define themselves.
 */
public class TavernService {

    private final RewardDAO      rewardDAO;
    private final CharacterDAO   characterDAO;
    private final ActivityLogDAO activityLog;

    public TavernService() {
        this.rewardDAO    = new RewardDAO();
        this.characterDAO  = new CharacterDAO();
        this.activityLog   = new ActivityLogDAO();
    }

    public record TavernResult(
            boolean success, String message) {}

    // ─────────────────────────────────────────────────────────
    //  ADD REWARD
    // ─────────────────────────────────────────────────────────

    public TavernResult addReward(String title,
                                  String description,
                                  int goldCost) {
        if (title == null || title.isBlank())
            return new TavernResult(false,
                    "Reward title cannot be empty.");

        if (goldCost < 1)
            return new TavernResult(false,
                    "Gold cost must be at least 1.");

        int userId = SessionManager.getInstance()
                .getCurrentUser().getId();

        Reward reward = new Reward(
                userId, title, description, goldCost);
        int id = rewardDAO.insert(reward);

        return id != -1
                ? new TavernResult(true,
                "Reward added: " + title)
                : new TavernResult(false,
                "Failed to save reward.");
    }

    // ─────────────────────────────────────────────────────────
    //  REDEEM REWARD
    // ─────────────────────────────────────────────────────────

    public TavernResult redeemReward(int rewardId,
                                     int goldCost) {
        CharacterStats stats = SessionManager
                .getInstance().getCurrentCharacter();
        if (stats == null)
            return new TavernResult(false,
                    "No active session.");

        if (stats.getGold() < goldCost)
            return new TavernResult(false,
                    "Not enough gold! You need "
                            + goldCost + " gold.");

        // Deduct gold
        stats.setGold(stats.getGold() - goldCost);
        characterDAO.update(stats);

        // Mark reward redeemed
        rewardDAO.redeem(rewardId);

        activityLog.log(stats.getUserId(), "REDEEM",
                "Spent " + goldCost + " gold");

        System.out.println("[Tavern] Redeemed reward."
                + " Gold remaining: " + stats.getGold());

        return new TavernResult(true,
                "Reward redeemed! -" + goldCost + " gold.");
    }

    // ─────────────────────────────────────────────────────────
    //  GET REWARDS
    // ─────────────────────────────────────────────────────────

    public List<Reward> getAllRewards(int userId) {
        return rewardDAO.findByUserId(userId);
    }

    public List<Reward> getAvailableRewards(int userId) {
        return rewardDAO.findAvailableByUserId(userId);
    }

    // ─────────────────────────────────────────────────────────
    //  DELETE REWARD
    // ─────────────────────────────────────────────────────────

    public TavernResult deleteReward(int rewardId) {
        boolean ok = rewardDAO.delete(rewardId);
        return ok
                ? new TavernResult(true, "Reward removed.")
                : new TavernResult(false,
                "Could not remove reward.");
    }
}