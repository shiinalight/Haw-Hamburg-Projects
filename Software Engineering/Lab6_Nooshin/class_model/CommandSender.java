package class_model;

/**
 * «boundary» CommandSender
 *
 * Responsibility (D — Doing):
 *   Format and send REST commands to the Cloud Service within 2 seconds
 *   (NFR-02). Return success or failure callbacks to AppController.
 *   Handles all outgoing command types: start_auto, pause, resume,
 *   return_home, room mode, region mode.
 *
 * Related FRs:  FR-04, FR-05, FR-06, FR-07, FR-10, FR-11
 * Related NFRs: NFR-02, NFR-08
 *
 * Associations:
 *   delegated by  AppController
 */
public class CommandSender {

    /** URL of the Cloud Service REST API. NFR-02. */
    private String cloudEndpoint;

    /** Reference back to AppController for success/failure callbacks. */
    private AppController appController;

    // ── Constructor ────────────────────────────────────────────────────────

    /**
     * Create CommandSender with cloud endpoint URL.
     * UC-04 step 2 — sends commands to this endpoint.
     */
    public CommandSender(String cloudEndpoint) {
        this.cloudEndpoint = cloudEndpoint;
    }

    /** Set back-reference to AppController for callbacks. */
    public void setAppController(AppController ac) {
        this.appController = ac;
    }

    // ── Methods derived from sequence diagram (Step 3.3) ──────────────────

    /**
     * Send a simple command to cloud (start_auto, pause, resume, return_home).
     * Simulates REST POST to cloud endpoint.
     * UC-04/05/06/07 step 2: CS -> Cloud : POST /command.
     */
    public void sendCommand(String commandType) {
        System.out.println("[CommandSender] POST " + cloudEndpoint
            + "/command {type: \"" + commandType + "\"}");
        // Simulate cloud response
        simulateCloudResponse(commandType);
    }

    /**
     * Send room mode command with selected room ID.
     * UC-09 step 4: sends roomId to cloud for robot relay.
     */
    public void sendRoomCommand(String roomId) {
        System.out.println("[CommandSender] POST " + cloudEndpoint
            + "/command {type: \"room_mode\", roomId: \"" + roomId + "\"}");
        simulateCloudResponse("room_mode");
    }

    /**
     * Send region cleaning command with boundary coordinates.
     * UC-10 step 4: sends coordinates to cloud for robot relay.
     */
    public void sendRegionCommand(double[] coordinates) {
        System.out.println("[CommandSender] POST " + cloudEndpoint
            + "/command {type: \"region_mode\", coordinates: [...]}");
        simulateCloudResponse("region_mode");
    }

    /**
     * Callback — command successfully relayed to robot.
     * Returns result to AppController.
     * UC-04 success branch: CS --> AC : onCommandSuccess("AUTO_MODE").
     */
    public void onCommandSuccess(String mode) {
        System.out.println("[CommandSender] Command success: " + mode);
        if (appController != null) {
            appController.onCommandSuccess(mode);
        }
    }

    /**
     * Callback — command failed (robot unreachable, battery low, etc.).
     * Returns failure reason to AppController.
     * UC-04 alt branches: CS --> AC : onCommandFailed(reason).
     */
    public void onCommandFailed(String reason) {
        System.out.println("[CommandSender] Command failed: " + reason);
        if (appController != null) {
            appController.onCommandFailed(reason);
        }
    }

    /** Simulate cloud response for prototype demonstration. */
    private void simulateCloudResponse(String commandType) {
        // In a real system this would be async HTTP response handling
        onCommandSuccess(commandType.toUpperCase() + "_STARTED");
    }
}
