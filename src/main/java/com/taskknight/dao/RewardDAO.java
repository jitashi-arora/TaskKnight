package com.taskknight.dao;

import com.taskknight.db.DatabaseManager;
import com.taskknight.model.Reward;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * RewardDAO — all DB operations for the rewards table.
 */
public class RewardDAO {

    private final Connection conn;

    public RewardDAO() {
        this.conn = DatabaseManager.getInstance()
                .getConnection();
    }

    // ── INSERT ────────────────────────────────────────────────

    public int insert(Reward reward) {
        String sql = """
            INSERT INTO rewards
                (user_id, title, description, gold_cost)
            VALUES (?, ?, ?, ?)
            """;
        try (PreparedStatement ps = conn.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1,    reward.getUserId());
            ps.setString(2, reward.getTitle());
            ps.setString(3, reward.getDescription());
            ps.setInt(4,    reward.getGoldCost());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                int id = keys.getInt(1);
                reward.setId(id);
                return id;
            }
        } catch (SQLException e) {
            System.err.println("[RewardDAO] Insert: "
                    + e.getMessage());
        }
        return -1;
    }

    // ── SELECT all for user ───────────────────────────────────

    public List<Reward> findByUserId(int userId) {
        String sql = """
            SELECT * FROM rewards
            WHERE user_id = ?
            ORDER BY redeemed ASC, gold_cost ASC
            """;
        List<Reward> list = new ArrayList<>();
        try (PreparedStatement ps =
                     conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("[RewardDAO] findByUserId: "
                    + e.getMessage());
        }
        return list;
    }

    // ── SELECT available (not redeemed) ──────────────────────

    public List<Reward> findAvailableByUserId(int userId) {
        String sql = """
            SELECT * FROM rewards
            WHERE user_id = ? AND redeemed = 0
            ORDER BY gold_cost ASC
            """;
        List<Reward> list = new ArrayList<>();
        try (PreparedStatement ps =
                     conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("[RewardDAO] findAvailable: "
                    + e.getMessage());
        }
        return list;
    }

    // ── REDEEM ────────────────────────────────────────────────

    public boolean redeem(int rewardId) {
        String sql = """
            UPDATE rewards SET
                redeemed    = 1,
                redeemed_at = datetime('now')
            WHERE id = ?
            """;
        try (PreparedStatement ps =
                     conn.prepareStatement(sql)) {
            ps.setInt(1, rewardId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[RewardDAO] Redeem: "
                    + e.getMessage());
        }
        return false;
    }

    // ── DELETE ────────────────────────────────────────────────

    public boolean delete(int rewardId) {
        String sql = "DELETE FROM rewards WHERE id = ?";
        try (PreparedStatement ps =
                     conn.prepareStatement(sql)) {
            ps.setInt(1, rewardId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[RewardDAO] Delete: "
                    + e.getMessage());
        }
        return false;
    }

    // ── PRIVATE HELPER ────────────────────────────────────────

    private Reward mapRow(ResultSet rs)
            throws SQLException {
        Reward r = new Reward();
        r.setId(rs.getInt("id"));
        r.setUserId(rs.getInt("user_id"));
        r.setTitle(rs.getString("title"));
        r.setDescription(rs.getString("description"));
        r.setGoldCost(rs.getInt("gold_cost"));
        r.setRedeemed(rs.getInt("redeemed") == 1);
        String redAt = rs.getString("redeemed_at");
        if (redAt != null)
            r.setRedeemedAt(LocalDateTime.parse(
                    redAt.replace(" ", "T")));
        return r;
    }
}