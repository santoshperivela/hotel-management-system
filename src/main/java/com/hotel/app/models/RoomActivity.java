package com.hotel.app.models;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a housekeeping / maintenance task assigned to a specific room.
 *
 * Thread-safety: individual field mutations are guarded by the
 * {@link com.hotel.app.services.ActivityService} ReentrantLock.
 */
public class RoomActivity {

    // ── Enums ─────────────────────────────────────────────────────────

    public enum ActivityType {
        CLEANING    ("🧹 Cleaning"),
        PREPARATION ("🛏 Preparation"),
        MAINTENANCE ("🔧 Maintenance"),
        INSPECTION  ("🔍 Inspection");

        private final String label;
        ActivityType(String label) { this.label = label; }
        @Override public String toString() { return label; }
    }

    public enum Status {
        PENDING     ("⏳ Pending",     "#fd7e14"),
        IN_PROGRESS ("🔄 In Progress", "#007bff"),
        COMPLETED   ("✔ Completed",   "#28a745"),
        CANCELLED   ("✖ Cancelled",   "#6c757d");

        private final String label;
        private final String color;
        Status(String label, String color) { this.label = label; this.color = color; }
        public String getLabel() { return label; }
        public String getColor() { return color; }
        @Override public String toString() { return label; }
    }

    // ── Fields ────────────────────────────────────────────────────────

    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    private final String       roomNumber;
    private final ActivityType activityType;
    private volatile Status    status;          // volatile for visibility across threads
    private final LocalDateTime timestamp;      // creation time (immutable)
    private volatile String    assignedAgent;   // who triggered it

    public RoomActivity(String roomNumber, ActivityType type,
                        Status status, String assignedAgent) {
        this.roomNumber    = roomNumber;
        this.activityType  = type;
        this.status        = status;
        this.assignedAgent = assignedAgent;
        this.timestamp     = LocalDateTime.now();
    }

    // ── Getters ───────────────────────────────────────────────────────
    public String       getRoomNumber()   { return roomNumber; }
    public ActivityType getActivityType() { return activityType; }
    public Status       getStatus()       { return status; }
    public String       getStatusLabel()  { return status.getLabel(); }
    public String       getStatusColor()  { return status.getColor(); }
    public LocalDateTime getTimestamp()   { return timestamp; }
    public String       getFormattedTime(){ return timestamp.format(FMT); }
    public String       getAssignedAgent(){ return assignedAgent; }

    /** Only called by ActivityService (under ReentrantLock). */
    public void setStatus(Status newStatus) { this.status = newStatus; }
}
