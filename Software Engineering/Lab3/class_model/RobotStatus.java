/**
 * «entity» RobotStatus
 *
 * Responsibility (K — Knowing):
 *   Hold the current robot operating state received from the robot firmware
 *   via the cloud status update. Provides getter methods for MapRenderer
 *   and AppController to read current values.
 *
 * Related FRs:  FR-14
 * Related NFRs: NFR-03
 *
 * Associations:
 *   updated by  StatusReceiver
 *   read by     MapRenderer
 *   read by     AppController
 */
public class RobotStatus {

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

    /** Default constructor — initialises robot as DOCKED with full battery. */
    public RobotStatus() {
        this.mode = "DOCKED";
        this.batteryLevel = 100;
        this.positionX = 0.0;
        this.positionY = 0.0;
        this.activeError = null;
    }

    // ── Methods derived from sequence diagram (Step 3.3) ──────────────────

    /**
     * Update all status fields from incoming cloud status JSON.
     * Called by StatusReceiver on every status update (≤5s interval, NFR-03).
     * UC-04 loop step, UC-13 step 5.
     */
    public void update(String mode, int battery, double posX, double posY, String error) {
        this.mode = mode;
        this.batteryLevel = battery;
        this.positionX = posX;
        this.positionY = posY;
        this.activeError = error;
    }

    /**
     * Returns current robot operating mode.
     * Called by MapRenderer (UC-08 step 4) and AppController.
     */
    public String getMode() {
        return mode;
    }

    /**
     * Returns robot position as double array [posX, posY].
     * Called by MapRenderer to draw robot marker on map (FR-13).
     */
    public double[] getPosition() {
        return new double[]{positionX, positionY};
    }

    /**
     * Returns current battery level percentage.
     * Called by MapScreen to display battery status (FR-14).
     */
    public int getBattery() {
        return batteryLevel;
    }

    /**
     * Returns current active error message, or null if none.
     * Called by AppController to check for errors.
     */
    public String getActiveError() {
        return activeError;
    }
}
