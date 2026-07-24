/**
 * «boundary» NotificationHandler
 *
 * Responsibility (D — Doing):
 *   Deliver push notifications to the user device when AppController
 *   signals a significant event. Creates Notification objects and
 *   dispatches them.
 *   Derived from: UC-14 steps 2–3 (App triggers; Cloud delivers).
 *   Triggered by UC-14 extend conditions:
 *   - UC-04: job completes or error occurs during cleaning
 *   - UC-07: robot successfully docks or fails to dock (extension 3a)
 *
 * Related FRs:  FR-17
 *
 * Associations:
 *   triggered by  AppController
 *   delivers      Notification
 */
public class NotificationHandler {
    /** Most recently created and dispatched Notification object.
     *  FR-17; UC-14 steps 2–3. */
    private Notification notification;
}
