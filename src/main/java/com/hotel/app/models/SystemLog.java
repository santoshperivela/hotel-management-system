package com.hotel.app.models;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class SystemLog implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final DateTimeFormatter DISPLAY_FORMATTER =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    private final String username;
    private final String action;
    private final LocalDateTime timestamp;

    public SystemLog(String username, String action) {
        this.username = username;
        this.action = action;
        this.timestamp = LocalDateTime.now();
    }

    public String getUsername() { return username; }
    public String getAction()   { return action; }
    public LocalDateTime getTimestamp() { return timestamp; }

    /** Formatted timestamp string for display in tables/feeds. */
    public String getFormattedTime() {
        return timestamp.format(DISPLAY_FORMATTER);
    }

    /** Convenience summary shown in the recent-activity feed. */
    public String getSummary() {
        return username + " — " + action;
    }
}
