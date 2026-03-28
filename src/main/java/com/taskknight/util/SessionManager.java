package com.taskknight.util;

import com.taskknight.model.CharacterStats;
import com.taskknight.model.User;

/**
 * SessionManager — Singleton
 *
 * Holds the currently logged-in user and their character
 * in memory for the duration of the app session.
 *
 * Any controller can call:
 *   SessionManager.getInstance().getCurrentUser()
 *   SessionManager.getInstance().getCurrentCharacter()
 */
public class SessionManager {

    private static SessionManager instance;

    private User currentUser;
    private CharacterStats currentCharacter;

    private SessionManager() {}

    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    // ── Login / Logout ────────────────────────────────────────

    public void login(User user, CharacterStats character) {
        this.currentUser      = user;
        this.currentCharacter = character;
        System.out.println("[Session] Logged in: "
                + user.getUsername());
    }

    public void logout() {
        System.out.println("[Session] Logged out: "
                + (currentUser != null ? currentUser.getUsername() : "?"));
        this.currentUser      = null;
        this.currentCharacter = null;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    // ── Getters / Setters ─────────────────────────────────────

    public User getCurrentUser() {
        return currentUser;
    }

    public CharacterStats getCurrentCharacter() {
        return currentCharacter;
    }

    public void setCurrentCharacter(CharacterStats c) {
        this.currentCharacter = c;
    }
}
