package com.taskknight.dao;

import com.taskknight.db.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * ActivityLogDAO — records every significant game event.
 * Used for history tracking and future analytics.
 */
public class ActivityLogDAO {

    private final Connection conn;

    public ActivityLogDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    /**
     * Logs any event for a user.
     * eventType examples: QUEST_COMPLETE, LEVEL_UP,
     *                     PENALTY, REDEEM, LOGIN
     */
    public void log(int userId, String eventType,
                    String details) {
        String sql = """
            INSERT INTO activity_logs
                (user_id, event_type, details)
            VALUES (?, ?, ?)
            """;
        try (PreparedStatement ps =
                     conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, eventType);
            ps.setString(3, details);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[ActivityLog] Failed: "
                    + e.getMessage());
        }
    }
}