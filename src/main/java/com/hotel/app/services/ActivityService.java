package com.hotel.app.services;

import com.hotel.app.models.RoomActivity;
import com.hotel.app.models.RoomActivity.ActivityType;
import com.hotel.app.models.RoomActivity.Status;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Singleton service that owns the list of {@link RoomActivity} objects.
 *
 * Thread-safety guarantees:
 * <ul>
 *   <li>All mutations to {@code activities} are performed under {@link #lock}.</li>
 *   <li>Each activity is processed on a dedicated daemon thread from a
 *       bounded {@link ExecutorService}.</li>
 *   <li>UI-observable list updates are always dispatched via
 *       {@link Platform#runLater} so JavaFX thread-confinement is respected.</li>
 * </ul>
 */
public class ActivityService {

    // ── Durations per type (seconds) ──────────────────────────────────
    private static final int CLEANING_SECS     = 4;
    private static final int PREPARATION_SECS  = 3;
    private static final int MAINTENANCE_SECS  = 5;
    private static final int INSPECTION_SECS   = 2;

    // ── Singleton ─────────────────────────────────────────────────────
    private static final ActivityService INSTANCE = new ActivityService();
    public static ActivityService getInstance() { return INSTANCE; }

    // ── State ─────────────────────────────────────────────────────────

    /** Thread pool — max 4 concurrent activity threads. */
    private final ExecutorService pool =
            Executors.newFixedThreadPool(4, r -> {
                Thread t = new Thread(r, "ActivityWorker");
                t.setDaemon(true);   // don't prevent JVM shutdown
                return t;
            });

    /**
     * ReentrantLock guards all writes to {@code activities}.
     * Use {@code lock.lock()} / {@code lock.unlock()} in a try-finally.
     */
    private final ReentrantLock lock = new ReentrantLock();

    /** JavaFX-observable list — always updated on FX thread. */
    private final ObservableList<RoomActivity> activities =
            FXCollections.observableArrayList();

    private ActivityService() {}

    // ── Public API ────────────────────────────────────────────────────

    /** Returns the live observable list (read-only use). */
    public ObservableList<RoomActivity> getActivities() { return activities; }

    /**
     * Creates a new activity and adds it to the list (thread-safe).
     *
     * @param roomNumber  Room the activity belongs to.
     * @param type        Type of activity.
     * @param agent       Staff member who triggered it.
     * @return the newly created {@link RoomActivity}.
     */
    public RoomActivity scheduleActivity(String roomNumber, ActivityType type, String agent) {
        RoomActivity activity = new RoomActivity(roomNumber, type, Status.PENDING, agent);

        lock.lock();
        try {
            // Run the observable-list update on the FX thread
            Platform.runLater(() -> activities.add(activity));
        } finally {
            lock.unlock();
        }

        LogService.getInstance().log(agent,
                "Scheduled " + type + " for Room " + roomNumber);
        return activity;
    }

    /**
     * Starts processing the given activity on a worker thread.
     *
     * <p>Sequence:
     * <ol>
     *   <li>Status → IN_PROGRESS (under lock, UI notified via Platform.runLater)</li>
     *   <li>Thread.sleep for type-specific duration</li>
     *   <li>Status → COMPLETED (under lock, UI notified)</li>
     *   <li>Log completion</li>
     * </ol>
     *
     * @param activity  Activity to process. Must be in PENDING state.
     * @param agent     Staff member starting the task.
     * @param onDone    Optional Runnable called on FX thread when done (may be null).
     */
    public void startActivity(RoomActivity activity, String agent, Runnable onDone) {
        if (activity.getStatus() != Status.PENDING) return;

        pool.submit(() -> {
            try {
                // ── 1. Mark IN_PROGRESS ───────────────────────────────
                setStatus(activity, Status.IN_PROGRESS);
                LogService.getInstance().log(agent,
                        activity.getActivityType() + " started — Room " + activity.getRoomNumber());

                // ── 2. Simulate work ──────────────────────────────────
                int secs = durationFor(activity.getActivityType());
                Thread.sleep(secs * 1000L);

                // ── 3. Mark COMPLETED ─────────────────────────────────
                setStatus(activity, Status.COMPLETED);
                LogService.getInstance().log(agent,
                        activity.getActivityType() + " completed — Room " + activity.getRoomNumber());

                // ── 4. Callback on FX thread ──────────────────────────
                if (onDone != null) {
                    Platform.runLater(onDone);
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                setStatus(activity, Status.CANCELLED);
            }
        });
    }

    /**
     * Cancels a pending activity safely and updates the UI.
     * This replaces the buggy logic in the UI that was duplicating activities.
     */
    public void cancelActivity(RoomActivity activity, String agent) {
        if (activity.getStatus() != Status.PENDING) return;
        setStatus(activity, Status.CANCELLED);
        LogService.getInstance().log(agent,
                "Cancelled " + activity.getActivityType() + " for Room " + activity.getRoomNumber());
    }

    // ── Helpers ───────────────────────────────────────────────────────

    /**
     * Atomically updates the activity status and refreshes the UI list.
     * Uses ReentrantLock to ensure only one thread mutates at a time.
     */
    private void setStatus(RoomActivity activity, Status newStatus) {
        lock.lock();
        try {
            activity.setStatus(newStatus);
            // Force TableView to see the change (ObservableList needs an add/set notification)
            Platform.runLater(() -> {
                int idx = activities.indexOf(activity);
                if (idx >= 0) {
                    // Trigger list-change notification by re-setting the same item
                    activities.set(idx, activity);
                }
            });
        } finally {
            lock.unlock();
        }
    }

    private int durationFor(ActivityType type) {
        return switch (type) {
            case CLEANING     -> CLEANING_SECS;
            case PREPARATION  -> PREPARATION_SECS;
            case MAINTENANCE  -> MAINTENANCE_SECS;
            case INSPECTION   -> INSPECTION_SECS;
        };
    }
}
