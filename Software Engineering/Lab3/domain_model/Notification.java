/**
 * «entity» Notification
 *
 * Responsibility (K — Knowing):
 *   Hold event type and message text for one push notification created
 *   and delivered by NotificationHandler (FR-17).
 *   Triggered when UC-14 extension conditions are met:
 *   - UC-04: cleaning job completes or error occurs during cleaning
 *   - UC-07: robot successfully docks or fails to dock (extension 3a)
 *   Derived from: UC-14 steps 2–4.
 *
 * Related FRs:  FR-17
 *
 * Associations:
 *   delivered by  NotificationHandler
 */
public class Notification {

    /** Event type — e.g. CLEANING_COMPLETE, BATTERY_LOW, DOCK_FAILED.
     *  FR-17; UC-14 step 2. */
    private String type;

    /** Human-readable push notification message text shown to user.
     *  FR-17; UC-14 steps 3–4. */
    private String message;

}
