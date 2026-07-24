package class_model;

/**
 * «boundary» NotificationHandler — Observer
 *
 * Observer Pattern (Group 1) — Lab 4.
 *
 * Now implements IRobotStatusObserver — automatically notified
 * when RobotStatus changes. Checks if the new state triggers
 * a push notification (job complete = DOCKED, error = ERROR).
 *
 * Related FRs: FR-17
 * Related NFRs: NFR-08
 *
 * @author Nooshin Pourkamali, Danny Gouda
 */
public class NotificationHandler implements IRobotStatusObserver {

    // ── Constructor ────────────────────────────────────────────────────────

    public NotificationHandler() {}

    // ── Observer Pattern — update() ────────────────────────────────────────

    /**
     * Called by RobotStatus.notifyObservers() when state changes.
     * NotificationHandler checks if the new state warrants a push notification.
     * UC-14 extends UC-07: fires when robot docks (DOCKED state).
     * UC-14 extends UC-04: fires when robot enters ERROR state.
     */
    @Override
    public void update(RobotStatus status) {
        if ("DOCKED".equals(status.getMode())) {
            showNotification("JOB_COMPLETE",
                "Cleaning complete — robot docked. Battery: "
                + status.getBattery() + "%");
        } else if ("ERROR".equals(status.getMode())) {
            showNotification("ERROR",
                "Robot error detected: " + status.getActiveError());
        }
    }

    // ── Notification delivery ──────────────────────────────────────────────

    /**
     * Deliver push notification to user's device.
     * UC-14 step 2.
     */
    public void showNotification(String type, String message) {
        Notification notification = new Notification(type, message);
        System.out.println("[NotificationHandler] Push: "
            + notification.toString());
    }
}
