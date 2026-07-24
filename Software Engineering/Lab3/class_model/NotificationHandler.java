/**
 * «boundary» NotificationHandler
 *
 * Responsibility (D — Doing):
 *   Receive notification triggers from AppController and deliver push
 *   notifications to the user's device. Creates Notification objects
 *   and displays them. Covers UC-14 ReceiveNotification.
 *
 * Related FRs:  FR-17
 * Related NFRs: NFR-08
 *
 * Associations:
 *   triggered by  AppController
 *   creates       Notification
 */
public class NotificationHandler {

    // ── Constructor ────────────────────────────────────────────────────────

    /** Default constructor. */
    public NotificationHandler() {
    }

    // ── Methods derived from sequence diagram (Step 3.3) ──────────────────

    /**
     * Deliver a push notification to the user's device.
     * Called by AppController.triggerNotification() — UC-14 step 2.
     * Creates a Notification object and displays it.
     */
    public void showNotification(String type, String message) {
        Notification notification = new Notification(type, message);
        System.out.println("[NotificationHandler] Push notification sent: "
            + notification.toString());
    }
}
