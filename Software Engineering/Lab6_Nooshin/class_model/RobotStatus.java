package class_model;

import java.util.ArrayList;
import java.util.List;

/**
 * «entity» RobotStatus — Observable Subject
 *
 * Observer Pattern (Group 1) — Lab 4.
 *
 * Now implements IRobotStatusObservable — when its state changes
 * (mode, battery, position, error), it automatically notifies
 * all registered observers (MapScreen, NotificationHandler).
 *
 * This replaces the manual callback chain from Lab 3 where
 * StatusReceiver had to explicitly call AppController, which
 * then called MapRenderer and MapScreen. Now RobotStatus notifies
 * observers directly — low coupling, open/closed principle.
 *
 * Related FRs: FR-14
 * Related NFRs: NFR-03
 *
 * @author Nooshin Pourkamali, Danny Gouda
 */
public class RobotStatus implements IRobotStatusObservable {

    /** Registered observers — notified on every state change. */
    private List<IRobotStatusObserver> observers = new ArrayList<>();

    /** Current operating mode — AUTO_MODE, PAUSED, RETURNING, DOCKED, ERROR. FR-14. */
    private String mode;

    /** Battery level as percentage 0–100. FR-14. */
    private int batteryLevel;

    /** Robot's current X coordinate on the SLAM map. FR-13. */
    private double positionX;

    /** Robot's current Y coordinate on the SLAM map. FR-13. */
    private double positionY;

    /** Current active error message, null if none. FR-14. */
    private String activeError;

    // ── Constructor ────────────────────────────────────────────────────────

    /** Initialises robot as DOCKED with full battery, no observers yet. */
    public RobotStatus() {
        this.mode = "DOCKED";
        this.batteryLevel = 100;
        this.positionX = 0.0;
        this.positionY = 0.0;
        this.activeError = null;
    }

    // ── Observer Pattern methods ───────────────────────────────────────────

    /**
     * Register an observer. Called during bootstrapping.
     * MapScreen and NotificationHandler register here.
     */
    @Override
    public void addObserver(IRobotStatusObserver observer) {
        observers.add(observer);
        System.out.println("[RobotStatus] Observer added: "
            + observer.getClass().getSimpleName());
    }

    /**
     * Remove a registered observer.
     */
    @Override
    public void removeObserver(IRobotStatusObserver observer) {
        observers.remove(observer);
        System.out.println("[RobotStatus] Observer removed: "
            + observer.getClass().getSimpleName());
    }

    /**
     * Notify all registered observers that state has changed.
     * Called automatically after update().
     * Each observer reacts according to its own responsibility.
     */
    @Override
    public void notifyObservers() {
        System.out.println("[RobotStatus] Notifying "
            + observers.size() + " observer(s)...");
        for (IRobotStatusObserver observer : observers) {
            observer.update(this);
        }
    }

    // ── State update ───────────────────────────────────────────────────────

    /**
     * Update all status fields from incoming cloud status data.
     * Automatically notifies all observers after update.
     * Called by StatusReceiver on every status push (≤5s, NFR-03).
     */
    public void update(String mode, int battery,
                       double posX, double posY, String error) {
        this.mode = mode;
        this.batteryLevel = battery;
        this.positionX = posX;
        this.positionY = posY;
        this.activeError = error;
        notifyObservers(); // Observer Pattern — automatic notification
    }

    // ── Getters ────────────────────────────────────────────────────────────

    public String getMode()        { return mode; }
    public int getBattery()        { return batteryLevel; }
    public double[] getPosition()  { return new double[]{positionX, positionY}; }
    public String getActiveError() { return activeError; }
}
