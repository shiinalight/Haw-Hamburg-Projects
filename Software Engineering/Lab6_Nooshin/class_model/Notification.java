package class_model;

/**
 * «entity» Notification
 *
 * Responsibility (K — Knowing):
 *   Represent a single push notification event — its type, message text,
 *   and timestamp. Created by NotificationHandler when a job completes
 *   or an error occurs (UC-14).
 *
 * Related FRs:  FR-17
 *
 * Associations:
 *   created by  NotificationHandler
 */
public class Notification {

    /** Type of notification — "JOB_COMPLETE" or "ERROR". FR-17. */
    private String type;

    /** Human-readable message shown to user. FR-17. */
    private String message;

    /** Timestamp when notification was generated. */
    private String timestamp;

    // ── Constructor ────────────────────────────────────────────────────────

    /**
     * Create a notification with given type and message.
     * Called by NotificationHandler — UC-14 step 2.
     */
    public Notification(String type, String message) {
        this.type = type;
        this.message = message;
        this.timestamp = java.time.LocalDateTime.now()
            .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    // ── Methods ────────────────────────────────────────────────────────────

    /** Returns notification type. */
    public String getType() {
        return type;
    }

    /** Returns notification message text. */
    public String getMessage() {
        return message;
    }

    /** Returns notification timestamp. */
    public String getTimestamp() {
        return timestamp;
    }

    /** Returns formatted string for display. */
    public String toString() {
        return "[" + timestamp + "] " + type + ": " + message;
    }
}
