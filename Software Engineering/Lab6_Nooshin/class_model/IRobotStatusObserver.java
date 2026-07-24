package class_model;

/**
 * «interface» IRobotStatusObserver
 *
 * Observer Pattern (Group 1) — Lab 4.
 *
 * Any class that wants to be notified when RobotStatus changes
 * must implement this interface.
 *
 * Observers in our UC cluster:
 *   - MapScreen     — updates the live map display
 *   - NotificationHandler — checks for job completion or errors
 *
 * Varying aspect: who observes robot status may change — new observers
 * can be added without modifying RobotStatus or StatusReceiver.
 *
 * @author Nooshin Pourkamali, Danny Gouda
 */
public interface IRobotStatusObserver {

    /**
     * Called by RobotStatus when its state changes.
     * Each observer reacts according to its own responsibility.
     *
     * @param status the updated RobotStatus subject
     */
    void update(RobotStatus status);
}
