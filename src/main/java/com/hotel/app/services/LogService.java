package com.hotel.app.services;

import com.hotel.app.models.SystemLog;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Singleton persistent store for all system activity logs.
 *
 * Logs are loaded from disk on first access and written back to
 * {@code system_logs.ser} every time a new entry is added.
 * The list is capped at {@link #MAX_LOGS} entries (oldest removed).
 */
public class LogService {

    /** Maximum number of log entries kept in memory and on disk. */
    private static final int MAX_LOGS = 1000;

    /** Singleton instance shared across the whole application. */
    private static final LogService INSTANCE = new LogService();

    /** In-memory log list — always newest-first (index 0 = newest). */
    private final List<SystemLog> logs = new ArrayList<>();

    /** Private constructor – loads persisted logs immediately. */
    private LogService() {
        List<SystemLog> persisted = DataManager.loadLogs();
        if (persisted != null && !persisted.isEmpty()) {
            logs.addAll(persisted);
            System.out.println("Loaded " + logs.size() + " system log(s) from disk.");
        }
    }

    public static LogService getInstance() { return INSTANCE; }

    // ── Write ─────────────────────────────────────────────────────────

    /**
     * Adds a new log entry (prepended so newest is always at index 0),
     * caps the list, and persists to disk immediately.
     */
    public void log(String username, String action) {
        logs.add(0, new SystemLog(username, action));

        // Cap at MAX_LOGS – remove excess tail entries (oldest)
        while (logs.size() > MAX_LOGS) {
            logs.remove(logs.size() - 1);
        }

        // Persist synchronously (fast for ≤1000 entries)
        DataManager.saveLogs(logs);

        // Also write to the existing flat-file audit trail (unchanged)
        DataManager.logAction(username + " - " + action);
    }

    // ── Read ──────────────────────────────────────────────────────────

    /** All logs, newest first (unmodifiable view). */
    public List<SystemLog> getAllLogs() {
        return Collections.unmodifiableList(logs);
    }

    /** Up to {@code limit} most-recent log entries. */
    public List<SystemLog> getRecentLogs(int limit) {
        return logs.stream().limit(limit).toList();
    }

    /**
     * Filters by keyword against username OR action string.
     * Passing {@code null}, blank text, or {@code "All"} returns everything.
     */
    public List<SystemLog> getFilteredLogs(String keyword) {
        if (keyword == null || keyword.isBlank() || keyword.equals("All")) {
            return getAllLogs();
        }
        String kw = keyword.toLowerCase();
        return logs.stream()
                .filter(l -> l.getUsername().toLowerCase().contains(kw)
                          || l.getAction().toLowerCase().contains(kw))
                .toList();
    }
}
