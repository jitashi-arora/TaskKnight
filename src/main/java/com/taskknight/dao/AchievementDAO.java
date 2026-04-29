package com.taskknight.dao;

import com.taskknight.db.DatabaseManager;
import com.taskknight.model.Achievement;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AchievementDAO {
    private final Connection conn;

    public AchievementDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    /** Saves a newly earned badge to the DB */
    public void insert(int userId, String key) {
        String sql = "INSERT OR IGNORE INTO achievements (user_id, achievement_key) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, key);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[AchievementDAO] Insert failed: " + e.getMessage());
        }
    }

    /** Loads all badges earned by a user */
    public List<Achievement> findByUserId(int userId) {
        String sql = "SELECT * FROM achievements WHERE user_id = ? ORDER BY earned_at DESC";
        List<Achievement> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Achievement a = new Achievement();
                a.setId(rs.getInt("id"));
                a.setUserId(rs.getInt("user_id"));
                a.setAchievementKey(rs.getString("achievement_key"));
                String date = rs.getString("earned_at");
                if (date != null) a.setEarnedAt(LocalDateTime.parse(date.replace(" ", "T")));
                list.add(a);
            }
        } catch (SQLException e) {
            System.err.println("[AchievementDAO] Find failed: " + e.getMessage());
        }
        return list;
    }
}