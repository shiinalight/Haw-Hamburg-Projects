package class_model;

/**
 * «boundary» CommandInput
 *
 * Responsibility (D — Doing):
 *   Receive user tap/gesture on screen and forward the command to AppController.
 *   Boundary between the User and the internal system.
 *   Derived from: UC-04 step 1, UC-05 step 1, UC-06 step 1, UC-07 step 1,
 *   UC-09 step 2, UC-10 step 2.
 *
 * Related FRs:  FR-04, FR-05, FR-06, FR-07, FR-10, FR-11
 * Related NFRs: NFR-07 (any primary function reachable within 3 taps)
 *
 * Associations:
 *   notifies  AppController
 */
public class CommandInput {

    /** Reference to AppController — forwards user taps to coordinate UC flow. */
    private AppController appController;

    // ── Constructor ────────────────────────────────────────────────────────

    /**
     * Create CommandInput with reference to AppController.
     * Wired during bootstrapping in UCClusterDemonstrator.
     */
    public CommandInput(AppController appController) {
        this.appController = appController;
    }

    // ── Methods derived from sequence diagram (Step 3.3) ──────────────────

    /**
     * User taps "Start" — forward to AppController.
     * UC-04 step 1: User -> CI : tap("Start"), CI -> AC : onStartCommand().
     */
    public void onStartCommand() {
        System.out.println("[CommandInput] User tapped Start.");
        appController.onStartCommand();
    }

    /**
     * User taps "Pause" — forward to AppController.
     * UC-05 step 1.
     */
    public void onPauseCommand() {
        System.out.println("[CommandInput] User tapped Pause.");
        appController.onPauseCommand();
    }

    /**
     * User taps "Resume" — forward to AppController.
     * UC-06 step 1.
     */
    public void onResumeCommand() {
        System.out.println("[CommandInput] User tapped Resume.");
        appController.onResumeCommand();
    }

    /**
     * User taps "Home" — forward to AppController.
     * UC-07 step 1.
     */
    public void onHomeCommand() {
        System.out.println("[CommandInput] User tapped Home.");
        appController.onHomeCommand();
    }

    /**
     * User selects a room segment on the map.
     * UC-09 step 2: User taps room segment.
     */
    public void onRoomSelected(String roomId) {
        System.out.println("[CommandInput] User selected room: " + roomId);
        appController.onRoomModeSelected(roomId);
    }

    /**
     * User finishes drawing a region boundary on the map.
     * UC-10 step 2: User draws boundary on map.
     */
    public void onRegionDrawn(double[] coordinates) {
        System.out.println("[CommandInput] User drew region boundary.");
        appController.onRegionDefined(coordinates);
    }

    /**
     * Start listening for user input — simulates user interactions
     * for the UC cluster demonstrator.
     */
    public void start() {
        System.out.println("[CommandInput] Ready — listening for user commands.");
        System.out.println("[CommandInput] Simulating UC-04: User taps Start...");
        onStartCommand();
    }
}
