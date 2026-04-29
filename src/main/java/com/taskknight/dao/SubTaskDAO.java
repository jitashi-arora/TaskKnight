package com.taskknight.dao;

import com.taskknight.db.DatabaseManager;
import com.taskknight.model.SubTask;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * SubTaskDAO — all DB operations for the subtasks table.
 *
 * Used exclusively by EPIC quests for boss battle mode.
 */
public class SubTaskDAO {

    private final Connection conn;

    public SubTaskDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    // ── INSERT ────────────────────────────────────────────────

    public int insert(SubTask subTask) {
        String sql = """
            INSERT INTO subtasks (quest_id, title, completed, order_index)
            VALUES (?, ?, ?, ?)
            """;
        try (PreparedStatement ps = conn.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1,    subTask.getQuestId());
            ps.setString(2, subTask.getTitle());
            ps.setInt(3,    subTask.isCompleted() ? 1 : 0);
            ps.setInt(4,    subTask.getOrderIndex());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                int id = keys.getInt(1);
                subTask.setId(id);
                return id;
            }
        } catch (SQLException e) {
            System.err.println("[SubTaskDAO] Insert failed: " + e.getMessage());
        }
        return -1;
    }

    // ── SELECT all for a quest ────────────────────────────────

    public List<SubTask> findByQuestId(int questId) {
        String sql = """
            SELECT * FROM subtasks
            WHERE quest_id = ?
            ORDER BY order_index ASC
            """;
        List<SubTask> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, questId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("[SubTaskDAO] findByQuestId failed: " + e.getMessage());
        }
        return list;
    }

    // ── MARK COMPLETE ─────────────────────────────────────────

    public boolean markCompleted(int subTaskId) {
        String sql = "UPDATE subtasks SET completed = 1 WHERE id = ?";
        return executeUpdate(sql, subTaskId);
    }

    // ── MARK INCOMPLETE ───────────────────────────────────────

    public boolean markIncomplete(int subTaskId) {
        String sql = "UPDATE subtasks SET completed = 0 WHERE id = ?";
        return executeUpdate(sql, subTaskId);
    }

    // ── DELETE all for quest ──────────────────────────────────

    public boolean deleteByQuestId(int questId) {
        String sql = "DELETE FROM subtasks WHERE quest_id = ?";
        return executeUpdate(sql, questId);
    }

    // ── COUNT helpers ─────────────────────────────────────────

    public int countTotal(int questId) {
        return count(questId, false);
    }

    public int countCompleted(int questId) {
        return count(questId, true);
    }

    private int count(int questId, boolean completedOnly) {
        String sql = completedOnly
                ? "SELECT COUNT(*) FROM subtasks WHERE quest_id = ? AND completed = 1"
                : "SELECT COUNT(*) FROM subtasks WHERE quest_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, questId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("[SubTaskDAO] count failed: " + e.getMessage());
        }
        return 0;
    }

    // ── PRIVATE HELPER ────────────────────────────────────────

    private boolean executeUpdate(String sql, int id) {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[SubTaskDAO] update failed: " + e.getMessage());
        }
        return false;
    }

    private SubTask mapRow(ResultSet rs) throws SQLException {
        SubTask s = new SubTask();
        s.setId(rs.getInt("id"));
        s.setQuestId(rs.getInt("quest_id"));
        s.setTitle(rs.getString("title"));
        s.setCompleted(rs.getInt("completed") == 1);
        s.setOrderIndex(rs.getInt("order_index"));
        return s;
    }
}