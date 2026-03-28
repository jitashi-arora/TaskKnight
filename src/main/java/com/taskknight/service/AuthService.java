package com.taskknight.service;

import com.taskknight.dao.CharacterDAO;
import com.taskknight.dao.UserDAO;
import com.taskknight.model.CharacterStats;
import com.taskknight.model.User;
import com.taskknight.util.SessionManager;
import org.mindrot.jbcrypt.BCrypt;

/**
 * AuthService — handles registration and login logic.
 *
 * Registration flow:
 *   1. Validate input
 *   2. Check username not taken
 *   3. Hash password with BCrypt
 *   4. Save User to DB
 *   5. Create fresh CharacterStats for that user
 *   6. Start session
 *
 * Login flow:
 *   1. Find user by username
 *   2. Verify password hash
 *   3. Load character stats
 *   4. Start session
 */
public class AuthService {

    private final UserDAO userDAO;
    private final CharacterDAO characterDAO;

    public AuthService() {
        this.userDAO      = new UserDAO();
        this.characterDAO = new CharacterDAO();
    }

    // ── Result wrapper returned to the Controller ─────────────
    public record AuthResult(boolean success, String message) {}

    // ─────────────────────────────────────────────────────────
    //  REGISTER
    // ─────────────────────────────────────────────────────────

    public AuthResult register(String username, String password,
                               String confirmPassword) {
        // 1. Basic validation
        if (username == null || username.trim().isEmpty())
            return new AuthResult(false, "Username cannot be empty.");

        if (username.trim().length() < 3)
            return new AuthResult(false,
                    "Username must be at least 3 characters.");

        if (username.trim().length() > 20)
            return new AuthResult(false,
                    "Username must be 20 characters or less.");

        if (password == null || password.length() < 6)
            return new AuthResult(false,
                    "Password must be at least 6 characters.");

        if (!password.equals(confirmPassword))
            return new AuthResult(false, "Passwords do not match.");

        // 2. Check username availability
        if (userDAO.usernameExists(username.trim()))
            return new AuthResult(false,
                    "Username already taken. Choose another.");

        // 3. Hash password with BCrypt (salt is built into hash)
        String hash = BCrypt.hashpw(password, BCrypt.gensalt(12));

        // 4. Create and save User
        User user = new User(username.trim(), hash, "bcrypt");
        int userId = userDAO.insert(user);

        if (userId == -1)
            return new AuthResult(false,
                    "Registration failed. Please try again.");

        // 5. Create fresh CharacterStats for this user
        CharacterStats stats = new CharacterStats();
        stats.setUserId(userId);
        characterDAO.insert(stats);

        // 6. Start session immediately after registration
        SessionManager.getInstance().login(user, stats);

        System.out.println("[Auth] Registered + logged in: "
                + username);
        return new AuthResult(true, "Welcome to TaskKnight, "
                + username + "!");
    }

    // ─────────────────────────────────────────────────────────
    //  LOGIN
    // ─────────────────────────────────────────────────────────

    public AuthResult login(String username, String password) {
        // 1. Validate input
        if (username == null || username.trim().isEmpty())
            return new AuthResult(false, "Please enter your username.");

        if (password == null || password.isEmpty())
            return new AuthResult(false, "Please enter your password.");

        // 2. Find user
        User user = userDAO.findByUsername(username.trim());
        if (user == null)
            return new AuthResult(false,
                    "Invalid username or password.");

        // 3. Verify password
        if (!BCrypt.checkpw(password, user.getPasswordHash()))
            return new AuthResult(false,
                    "Invalid username or password.");

        // 4. Load character stats
        CharacterStats stats =
                characterDAO.findByUserId(user.getId());

        if (stats == null) {
            // Safety net — create stats if missing
            stats = new CharacterStats();
            stats.setUserId(user.getId());
            characterDAO.insert(stats);
        }

        // 5. Start session
        SessionManager.getInstance().login(user, stats);

        System.out.println("[Auth] Login success: " + username);
        return new AuthResult(true, "Welcome back, "
                + user.getUsername() + "!");
    }
}