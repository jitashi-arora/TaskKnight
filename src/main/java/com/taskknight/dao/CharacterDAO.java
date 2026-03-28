package com.taskknight.dao;

import com.taskknight.db.DatabaseManager;
import com.taskknight.model.CharacterStats;
import com.taskknight.model.CharacterStats.AvatarState;

import java.sql.*;

/**
 * CharacterDAO — all DB operations for the characters table.
 *
 * Methods:
 *   insert()        — create character for new user
 *   findByUserId()  — load character stats for dashboard
 *   update()        — save XP, HP, gold, stats changes
 */
public class CharacterDAO {

    private final Connection conn;

    public CharacterDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    // ─────────────────────────────────────────────────────────
    //  INSERT — Create character for a new user
    // ─────────────────────────────────────────────────────────

    /**
     * Creates a fresh character record for a newly registered user.
     * All stats start at default values defined in CharacterStats().
     */
    public int insert(CharacterStats stats) {
        String sql = """
            INSERT INTO characters
              (user_id, level, current_xp, xp_to_next,
               hp, max_hp, gold,
               strength, intelligence, spirit, avatar_state)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (PreparedStatement ps = conn.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1,    stats.getUserId());
            ps.setInt(2,    stats.getLevel());
            ps.setInt(3,    stats.getCurrentXP());
            ps.setInt(4,    stats.getXpToNext());
            ps.setInt(5,    stats.getHp());
            ps.setInt(6,    stats.getMaxHp());
            ps.setInt(7,    stats.getGold());
            ps.setInt(8,    stats.getStrength());
            ps.setInt(9,    stats.getIntelligence());
            ps.setInt(10,   stats.getSpirit());
            ps.setString(11, stats.getAvatarState().name());
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                int newId = keys.getInt(1);
                stats.setId(newId);
                System.out.println("[CharacterDAO] Created character"
                        + " for userId=" + stats.getUserId());
                return newId;
            }

        } catch (SQLException e) {
            System.err.println("[CharacterDAO] Insert failed: "
                    + e.getMessage());
        }
        return -1;
    }

    // ─────────────────────────────────────────────────────────
    //  SELECT — Load character by userId
    // ─────────────────────────────────────────────────────────

    /**
     * Loads the character stats for the logged-in user.
     * Called every time the dashboard opens.
     */
    public CharacterStats findByUserId(int userId) {
        String sql = "SELECT * FROM characters WHERE user_id = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return mapRow(rs);
            }

        } catch (SQLException e) {
            System.err.println("[CharacterDAO] findByUserId failed: "
                    + e.getMessage());
        }
        return null;
    }

    // ─────────────────────────────────────────────────────────
    //  UPDATE — Save all stat changes
    // ─────────────────────────────────────────────────────────

    /**
     * Saves the current state of a CharacterStats object to DB.
     * Called after: quest completion, penalty, level-up, tavern.
     */
    public boolean update(CharacterStats stats) {
        String sql = """
            UPDATE characters SET
                level        = ?,
                current_xp   = ?,
                xp_to_next   = ?,
                hp           = ?,
                max_hp       = ?,
                gold         = ?,
                strength     = ?,
                intelligence = ?,
                spirit       = ?,
                avatar_state = ?
            WHERE user_id = ?
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1,    stats.getLevel());
            ps.setInt(2,    stats.getCurrentXP());
            ps.setInt(3,    stats.getXpToNext());
            ps.setInt(4,    stats.getHp());
            ps.setInt(5,    stats.getMaxHp());
            ps.setInt(6,    stats.getGold());
            ps.setInt(7,    stats.getStrength());
            ps.setInt(8,    stats.getIntelligence());
            ps.setInt(9,    stats.getSpirit());
            ps.setString(10, stats.getAvatarState().name());
            ps.setInt(11,   stats.getUserId());

            int rows = ps.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            System.err.println("[CharacterDAO] Update failed: "
                    + e.getMessage());
        }
        return false;
    }

    // ─────────────────────────────────────────────────────────
    //  PRIVATE HELPER
    // ─────────────────────────────────────────────────────────

    private CharacterStats mapRow(ResultSet rs) throws SQLException {
        CharacterStats stats = new CharacterStats();
        stats.setId(rs.getInt("id"));
        stats.setUserId(rs.getInt("user_id"));
        stats.setLevel(rs.getInt("level"));
        stats.setCurrentXP(rs.getInt("current_xp"));
        stats.setXpToNext(rs.getInt("xp_to_next"));
        stats.setHp(rs.getInt("hp"));
        stats.setMaxHp(rs.getInt("max_hp"));
        stats.setGold(rs.getInt("gold"));
        stats.setStrength(rs.getInt("strength"));
        stats.setIntelligence(rs.getInt("intelligence"));
        stats.setSpirit(rs.getInt("spirit"));
        stats.setAvatarState(
                AvatarState.valueOf(rs.getString("avatar_state"))
        );
        return stats;
    }
}