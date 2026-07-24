package class_model;

/**
 * «interface» IRobotStatusObservable
 *
 * Observer Pattern (Group 1) — Lab 4.
 *
 * Subject interface — implemented by RobotStatus.
 * Defines the contract for registering, removing, and notifying observers.
 *
 * Following the lecture example (IObservableValue from Observer_Demo_App).
 *
 * @author Nooshin Pourkamali, Danny Gouda
 */
public interface IRobotStatusObservable {

    /**
     * Register an observer to be notified on state change.
     * UC-08: MapScreen registers to receive live map updates.
     * UC-14: NotificationHandler registers to receive error/completion events.
     */
    void addObserver(IRobotStatusObserver observer);

    /**
     * Remove a previously registered observer.
     */
    void removeObserver(IRobotStatusObserver observer);

    /**
     * Notify all registered observers that state has changed.
     * Called internally by RobotStatus after update().
     */
    void notifyObservers();
}
