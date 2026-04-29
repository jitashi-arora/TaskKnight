package com.taskknight.db;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * DatabaseManager — Singleton
 *
 * Responsibilities:
 *   1. Create the SQLite database file on first run
 *   2. Provide a Connection object to all DAO classes
 *   3. Create all tables if they don't already exist
 *
 * Singleton pattern ensures only ONE connection exists
 * at a time throughout the entire application lifecycle.
 */
public class DatabaseManager {

    // ── The database file will be created at:
    //    C:\Users\<you>\AppData\Roaming\TaskKnight\taskknight.db
    private static final String DB_FOLDER =
            System.getProperty("user.home") + File.separator +
                    "AppData" + File.separator + "Roaming" + File.separator +
                    "TaskKnight";

    private static final String DB_PATH =
            DB_FOLDER + File.separator + "taskknight.db";

    private static final String DB_URL =
            "jdbc:sqlite:" + DB_PATH;

    // ── Singleton instance ────────────────────────────────────
    private static DatabaseManager instance;
    private Connection connection;

    // ── Private constructor — no one can call new DatabaseManager()
    private DatabaseManager() {
        initializeDatabase();
    }

    /**
     * Returns the single instance of DatabaseManager.
     * Creates it on first call (lazy initialization).
     */
    public static DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    /**
     * Returns the active SQLite connection.
     * All DAO classes call this to get the connection.
     */
    public Connection getConnection() {
        return connection;
    }

    // ─────────────────────────────────────────────────────────
    //  PRIVATE METHODS
    // ─────────────────────────────────────────────────────────

    /**
     * Step 1: Ensure the folder exists.
     * Step 2: Open (or create) the SQLite database file.
     * Step 3: Create all tables.
     */
    private void initializeDatabase() {
        try {
            // Create the AppData folder if it doesn't exist
            File folder = new File(DB_FOLDER);
            if (!folder.exists()) {
                folder.mkdirs();
                System.out.println("[DB] Created folder: " + DB_FOLDER);
            }

            // Open connection — SQLite creates the file if missing
            connection = DriverManager.getConnection(DB_URL);
            System.out.println("[DB] Connected to: " + DB_PATH);

            // Enable foreign key support (off by default in SQLite)
            try (Statement stmt = connection.createStatement()) {
                stmt.execute("PRAGMA foreign_keys = ON;");
            }

            // Create all tables
            createTables();
            System.out.println("[DB] All tables ready.");

        } catch (SQLException e) {
            System.err.println("[DB] FATAL: Could not initialize database.");
            e.printStackTrace();
            throw new RuntimeException("Database initialization failed.", e);
        }
    }

    /**
     * Creates all 7 tables if they do not already exist.
     * Safe to call every time the app starts — IF NOT EXISTS
     * means it won't wipe existing data.
     */
    private void createTables() throws SQLException {
        try (Statement stmt = connection.createStatement()) {

// Update the users table section in DatabaseManager.java
            stmt.execute("""
    CREATE TABLE IF NOT EXISTS users (
        id              INTEGER PRIMARY KEY AUTOINCREMENT,
        username        TEXT    NOT NULL UNIQUE,
        password_hash   TEXT    NOT NULL,
        salt            TEXT    NOT NULL,
        created_at      TEXT    DEFAULT (datetime('now')),
        current_streak  INTEGER DEFAULT 0,
        last_login_date TEXT,
        avatar_path     TEXT              -- <--- ADD THIS LINE
    );
""");
            // ── 2. CHARACTERS ─────────────────────────────────
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS characters (
                    id           INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id      INTEGER NOT NULL UNIQUE,
                    level        INTEGER DEFAULT 1,
                    current_xp   INTEGER DEFAULT 0,
                    xp_to_next   INTEGER DEFAULT 100,
                    hp           INTEGER DEFAULT 100,
                    max_hp       INTEGER DEFAULT 100,
                    gold         INTEGER DEFAULT 0,
                    strength     INTEGER DEFAULT 5,
                    intelligence INTEGER DEFAULT 5,
                    spirit       INTEGER DEFAULT 5,
                    avatar_state TEXT    DEFAULT 'HEALTHY',
                    FOREIGN KEY (user_id) REFERENCES users(id)
                );
            """);

            // ── 3. QUESTS ─────────────────────────────────────
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS quests (
                    id            INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id       INTEGER NOT NULL,
                    title         TEXT    NOT NULL,
                    description   TEXT,
                    type          TEXT    NOT NULL,
                    category      TEXT    NOT NULL,
                    status        TEXT    DEFAULT 'ACTIVE',
                    xp_reward     INTEGER DEFAULT 50,
                    gold_reward   INTEGER DEFAULT 10,
                    difficulty    INTEGER DEFAULT 1,
                    deadline      TEXT,
                    completed_at  TEXT,
                    last_reset_at TEXT,
                    FOREIGN KEY (user_id) REFERENCES users(id)
                );
            """);

            // ── 4. SUBTASKS ───────────────────────────────────
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS subtasks (
                    id          INTEGER PRIMARY KEY AUTOINCREMENT,
                    quest_id    INTEGER NOT NULL,
                    title       TEXT    NOT NULL,
                    completed   INTEGER DEFAULT 0,
                    order_index INTEGER DEFAULT 0,
                    FOREIGN KEY (quest_id)
                        REFERENCES quests(id)
                        ON DELETE CASCADE
                );
            """);

            // ── 5. INVENTORY ──────────────────────────────────
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS inventory (
                    id             INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id        INTEGER NOT NULL,
                    item_name      TEXT    NOT NULL,
                    item_type      TEXT    NOT NULL,
                    level_required INTEGER DEFAULT 1,
                    equipped       INTEGER DEFAULT 0,
                    image_path     TEXT,
                    FOREIGN KEY (user_id) REFERENCES users(id)
                );
            """);

            // ── 6. REWARDS (Tavern) ───────────────────────────
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS rewards (
                    id          INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id     INTEGER NOT NULL,
                    title       TEXT    NOT NULL,
                    description TEXT,
                    gold_cost   INTEGER DEFAULT 50,
                    redeemed    INTEGER DEFAULT 0,
                    redeemed_at TEXT,
                    FOREIGN KEY (user_id) REFERENCES users(id)
                );
            """);

            // ── 7. ACTIVITY LOGS ──────────────────────────────
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS activity_logs (
                    id         INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id    INTEGER NOT NULL,
                    event_type TEXT    NOT NULL,
                    details    TEXT,
                    timestamp  TEXT    DEFAULT (datetime('now')),
                    FOREIGN KEY (user_id) REFERENCES users(id)
                );
            """);

            // ── 8. ACHIEVEMENTS ──────────────────────────────
            stmt.execute("""
    CREATE TABLE IF NOT EXISTS achievements (
        id              INTEGER PRIMARY KEY AUTOINCREMENT,
        user_id         INTEGER NOT NULL,
        achievement_key TEXT    NOT NULL,
        earned_at       TEXT    DEFAULT (datetime('now')),
        UNIQUE(user_id, achievement_key),
        FOREIGN KEY (user_id) REFERENCES users(id)
    );
""");
        }
    }

    /**
     * Call this when the application shuts down.
     * Closes the SQLite connection cleanly.
     */
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("[DB] Connection closed.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}