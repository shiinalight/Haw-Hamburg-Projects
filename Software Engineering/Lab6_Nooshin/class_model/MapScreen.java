package class_model;

/**
 * «boundary» MapScreen — Observer
 *
 * Observer Pattern (Group 1) — Lab 4.
 *
 * Now implements IRobotStatusObserver — automatically notified
 * when RobotStatus changes. Updates the map display and status text
 * without needing AppController to manually call it.
 *
 * Related FRs: FR-08, FR-13, FR-14, FR-16
 * Related NFRs: NFR-07, NFR-08
 *
 * @author Nooshin Pourkamali, Danny Gouda
 */
public class MapScreen implements IRobotStatusObserver {

    /** Currently displayed status text. */
    private String currentStatus;

    /** Currently displayed voice command text. FR-16. */
    private String voiceStatusText;

    /** Currently displayed rendered map. */
    private String currentMap;

    // ── Constructor ────────────────────────────────────────────────────────

    public MapScreen() {
        this.currentStatus = "Idle";
        this.voiceStatusText = "No voice command yet";
        this.currentMap = "";
    }

    // ── Observer Pattern — update() ────────────────────────────────────────

    /**
     * Called by RobotStatus.notifyObservers() when state changes.
     * MapScreen reacts by updating the status display.
     * Replaces manual AppController → MapScreen calls from Lab 3.
     */
    @Override
    public void update(RobotStatus status) {
        this.currentStatus = status.getMode();
        double[] pos = status.getPosition();
        System.out.println("[MapScreen] Observer update received —"
            + " mode: " + status.getMode()
            + " | battery: " + status.getBattery() + "%"
            + " | position: (" + pos[0] + ", " + pos[1] + ")");
        if (status.getActiveError() != null) {
            showError("Robot error: " + status.getActiveError());
        }
    }

    // ── Display methods ────────────────────────────────────────────────────

    /** Display rendered map — called by AppController after rendering. */
    public void displayMap(String renderedMap) {
        this.currentMap = renderedMap;
        System.out.println("[MapScreen] Map: " + renderedMap);
    }

    /** Display voice command status — UC-13. FR-16. */
    public void displayVoiceStatus(String voiceText) {
        this.voiceStatusText = voiceText;
        System.out.println("[MapScreen] " + voiceText);
    }

    /** Show error message within 3 seconds. NFR-08. */
    public void showError(String message) {
        System.out.println("[MapScreen] ERROR: " + message);
    }

    /** Show status text. */
    public void showStatus(String statusText) {
        this.currentStatus = statusText;
        System.out.println("[MapScreen] Status: " + statusText);
    }

    public String getCurrentStatus() { return currentStatus; }
}
