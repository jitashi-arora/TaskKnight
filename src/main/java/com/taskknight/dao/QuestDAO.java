package com.taskknight.dao;

import com.taskknight.db.DatabaseManager;
import com.taskknight.model.Quest;
import com.taskknight.model.Quest.*;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * QuestDAO — all DB operations for the quests table.
 */
public class QuestDAO {

    private final Connection conn;

    public QuestDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    // ─────────────────────────────────────────────────────────
    //  INSERT
    // ─────────────────────────────────────────────────────────

    public int insert(Quest quest) {
        String sql = """
            INSERT INTO quests
              (user_id, title, description, type, category,
               status, xp_reward, gold_reward, difficulty, deadline)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (PreparedStatement ps = conn.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1,    quest.getUserId());
            ps.setString(2, quest.getTitle());
            ps.setString(3, quest.getDescription());
            ps.setString(4, quest.getType().name());
            ps.setString(5, quest.getCategory().name());
            ps.setString(6, quest.getStatus().name());
            ps.setInt(7,    quest.getXpReward());
            ps.setInt(8,    quest.getGoldReward());
            ps.setInt(9,    quest.getDifficulty());
            ps.setString(10, quest.getDeadline() != null
                    ? quest.getDeadline().toString() : null);
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                int newId = keys.getInt(1);
                quest.setId(newId);
                return newId;
            }

        } catch (SQLException e) {
            System.err.println("[QuestDAO] Insert failed: "
                    + e.getMessage());
        }
        return -1;
    }

    // ─────────────────────────────────────────────────────────
    //  SELECT — All active quests for a user
    // ─────────────────────────────────────────────────────────

    public List<Quest> findActiveByUserId(int userId) {
        String sql = """
            SELECT * FROM quests
            WHERE user_id = ? AND status = 'ACTIVE'
            ORDER BY deadline ASC
            """;
        return queryList(sql, userId);
    }

    // ─────────────────────────────────────────────────────────
    //  SELECT — All quests (for quest log screen)
    // ─────────────────────────────────────────────────────────

    public List<Quest> findAllByUserId(int userId) {
        String sql = """
            SELECT * FROM quests
            WHERE user_id = ?
            ORDER BY id DESC
            """;
        return queryList(sql, userId);
    }

    // ─────────────────────────────────────────────────────────
    //  SELECT — Daily quests (for daily reset check)
    // ─────────────────────────────────────────────────────────

    public List<Quest> findDailyByUserId(int userId) {
        String sql = """
            SELECT * FROM quests
            WHERE user_id = ? AND type = 'DAILY'
            """;
        return queryList(sql, userId);
    }

    // ─────────────────────────────────────────────────────────
    //  UPDATE — Mark quest as completed
    // ─────────────────────────────────────────────────────────

    public boolean markCompleted(int questId) {
        String sql = """
            UPDATE quests SET
                status       = 'COMPLETED',
                completed_at = datetime('now')
            WHERE id = ?
            """;
        return executeUpdate(sql, questId);
    }

    // ─────────────────────────────────────────────────────────
    //  UPDATE — Mark quest as failed (penalty trigger)
    // ─────────────────────────────────────────────────────────

    public boolean markFailed(int questId) {
        String sql = "UPDATE quests SET status = 'FAILED' WHERE id = ?";
        return executeUpdate(sql, questId);
    }

    // ─────────────────────────────────────────────────────────
    //  UPDATE — Reset daily quest
    // ─────────────────────────────────────────────────────────

    public boolean resetDaily(int questId) {
        String sql = """
            UPDATE quests SET
                status        = 'ACTIVE',
                completed_at  = NULL,
                last_reset_at = datetime('now')
            WHERE id = ?
            """;
        return executeUpdate(sql, questId);
    }

    // ─────────────────────────────────────────────────────────
    //  DELETE
    // ─────────────────────────────────────────────────────────

    public boolean delete(int questId) {
        String sql = "DELETE FROM quests WHERE id = ?";
        return executeUpdate(sql, questId);
    }

    // ─────────────────────────────────────────────────────────
    //  PRIVATE HELPERS
    // ─────────────────────────────────────────────────────────

    private List<Quest> queryList(String sql, int userId) {
        List<Quest> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("[QuestDAO] Query failed: "
                    + e.getMessage());
        }
        return list;
    }

    private boolean executeUpdate(String sql, int id) {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[QuestDAO] Update failed: "
                    + e.getMessage());
        }
        return false;
    }

    private Quest mapRow(ResultSet rs) throws SQLException {
        Quest q = new Quest();
        q.setId(rs.getInt("id"));
        q.setUserId(rs.getInt("user_id"));
        q.setTitle(rs.getString("title"));
        q.setDescription(rs.getString("description"));
        q.setType(QuestType.valueOf(rs.getString("type")));
        q.setCategory(QuestCategory.valueOf(rs.getString("category")));
        q.setStatus(QuestStatus.valueOf(rs.getString("status")));
        q.setXpReward(rs.getInt("xp_reward"));
        q.setGoldReward(rs.getInt("gold_reward"));
        q.setDifficulty(rs.getInt("difficulty"));

        String deadline = rs.getString("deadline");
        if (deadline != null)
            q.setDeadline(LocalDateTime.parse(
                    deadline.replace(" ", "T")));

        String completedAt = rs.getString("completed_at");
        if (completedAt != null)
            q.setCompletedAt(LocalDateTime.parse(
                    completedAt.replace(" ", "T")));

        return q;
    }
}