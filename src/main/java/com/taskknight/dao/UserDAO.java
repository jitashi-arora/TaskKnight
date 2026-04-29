package com.taskknight.dao;

import com.taskknight.db.DatabaseManager;
import com.taskknight.model.User;

import java.sql.*;
import java.time.LocalDateTime;

/**
 * UserDAO — handles all database operations for the users table.
 *
 * Methods:
 *   insert()       — register a new user
 *   findByUsername() — used during login
 *   findById()     — load a user by their ID
 *   usernameExists() — check before registration
 */
public class UserDAO {

    private final Connection conn;

    public UserDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    // ─────────────────────────────────────────────────────────
    //  INSERT — Register new user
    // ─────────────────────────────────────────────────────────

    /**
     * Inserts a new user into the database.
     * Returns the auto-generated ID, or -1 if it failed.
     */
    public int insert(User user) {
        String sql = """
            INSERT INTO users (username, password_hash, salt)
            VALUES (?, ?, ?)
            """;

        try (PreparedStatement ps = conn.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPasswordHash());
            ps.setString(3, user.getSalt());
            ps.executeUpdate();

            // Get the auto-generated ID back
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                int newId = keys.getInt(1);
                user.setId(newId);
                System.out.println("[UserDAO] Inserted user: "
                        + user.getUsername() + " (id=" + newId + ")");
                return newId;
            }

        } catch (SQLException e) {
            System.err.println("[UserDAO] Insert failed: "
                    + e.getMessage());
        }
        return -1;
    }

    // ─────────────────────────────────────────────────────────
    //  SELECT — Find by username (used at login)
    // ─────────────────────────────────────────────────────────

    /**
     * Finds a user by their username.
     * Returns null if not found.
     */
    public User findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return mapRow(rs);
            }

        } catch (SQLException e) {
            System.err.println("[UserDAO] findByUsername failed: "
                    + e.getMessage());
        }
        return null;
    }

    // ─────────────────────────────────────────────────────────
    //  SELECT — Find by ID
    // ─────────────────────────────────────────────────────────

    /**
     * Finds a user by their ID.
     * Returns null if not found.
     */
    public User findById(int id) {
        String sql = "SELECT * FROM users WHERE id = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return mapRow(rs);
            }

        } catch (SQLException e) {
            System.err.println("[UserDAO] findById failed: "
                    + e.getMessage());
        }
        return null;
    }

    // ─────────────────────────────────────────────────────────
    //  CHECK — Does username already exist?
    // ─────────────────────────────────────────────────────────

    /**
     * Returns true if the username is already taken.
     * Used during registration validation.
     */
    public boolean usernameExists(String username) {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            System.err.println("[UserDAO] usernameExists failed: "
                    + e.getMessage());
        }
        return false;
    }

    // ─────────────────────────────────────────────────────────
    //  PRIVATE HELPER — Map a ResultSet row to a User object
    // ─────────────────────────────────────────────────────────

    private User mapRow(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setSalt(rs.getString("salt"));

        // ADD THESE TWO LINES
        user.setCurrentStreak(rs.getInt("current_streak"));
        user.setLastLoginDate(rs.getString("last_login_date"));
        user.setAvatarPath(rs.getString("avatar_path"));
        String createdAt = rs.getString("created_at");
        if (createdAt != null) {
            user.setCreatedAt(java.time.LocalDateTime.parse(createdAt.replace(" ", "T")));
        }
        return user;
    }

    public void updateStreak(int userId, int streak, String date) {
        String sql = "UPDATE users SET current_streak = ?, last_login_date = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, streak);
            ps.setString(2, date);
            ps.setInt(3, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[UserDAO] Streak update failed: " + e.getMessage());
        }
    }
    public void updateAvatar(int userId, String path) {
        String sql = "UPDATE users SET avatar_path = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, path);
            ps.setInt(2, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[UserDAO] Avatar update failed: " + e.getMessage());
        }
    }
}