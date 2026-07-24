/**
 * «boundary» MapScreen
 *
 * Responsibility (D — Doing):
 *   Display the rendered map, robot status, voice command status, and
 *   error/info messages to the user. Acts as the main UI boundary between
 *   the system and the User actor.
 *
 * Related FRs:  FR-08, FR-13, FR-14, FR-16
 * Related NFRs: NFR-07, NFR-08
 *
 * Associations:
 *   receives from  AppController
 *   receives from  MapRenderer
 */
public class MapScreen {

    /** Currently displayed status text shown to user. */
    private String currentStatus;

    /** Currently displayed voice command text. FR-16. */
    private String voiceStatusText;

    // ── Constructor ────────────────────────────────────────────────────────

    /** Default constructor — initialises with idle status. */
    public MapScreen() {
        this.currentStatus = "Idle";
        this.voiceStatusText = "No voice command yet";
    }

    // ── Methods derived from sequence diagram (Step 3.3) ──────────────────

    /**
     * Display the rendered map to the user.
     * Called by AppController after MapRenderer finishes rendering.
     * UC-04 loop: AC -> MS : displayMap(renderedMap).
     */
    public void displayMap(String renderedMap) {
        System.out.println("[MapScreen] Displaying map: " + renderedMap);
    }

    /**
     * Display voice command status on the map screen.
     * Called by AppController after UC-13 voice status is rendered.
     * UC-13 step 7: AC -> MS : displayVoiceStatus(...).
     */
    public void displayVoiceStatus(String voiceText) {
        this.voiceStatusText = voiceText;
        System.out.println("[MapScreen] " + voiceText);
    }

    /**
     * Show an error message to the user within 3 seconds (NFR-08).
     * Called by AppController on command failure or connection error.
     * UC-04 alt branches: AC -> MS : showError(...).
     */
    public void showError(String message) {
        System.out.println("[MapScreen] ERROR: " + message);
    }

    /**
     * Show current robot status text on the screen.
     * Called by AppController and MapScreen itself (self-call in sequence diagram).
     * UC-04 loop: MS -> MS : showStatus("Auto Mode — Cleaning").
     */
    public void showStatus(String statusText) {
        this.currentStatus = statusText;
        System.out.println("[MapScreen] Status: " + statusText);
    }

    /** Returns currently displayed status text. */
    public String getCurrentStatus() {
        return currentStatus;
    }
}
