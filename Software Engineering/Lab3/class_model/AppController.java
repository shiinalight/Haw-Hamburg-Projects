/**
 * «control» AppController
 *
 * Responsibility (D — Doing):
 *   Central coordinator for the UC cluster. Receives user commands from
 *   CommandInput, delegates to CommandSender for cloud relay, receives
 *   status callbacks from StatusReceiver, instructs MapRenderer to update
 *   the visual map, and triggers NotificationHandler for push notifications.
 *
 * OO Design: AppController never touches data directly — it delegates
 * to expert concepts. High cohesion (only coordinates), low coupling
 * (doesn't know data formats).
 *
 * Related FRs:  FR-04, FR-05, FR-06, FR-07, FR-10, FR-11, FR-14, FR-17
 * Related NFRs: NFR-02, NFR-07, NFR-08
 *
 * Associations:
 *   notified by    CommandInput
 *   delegates to   CommandSender
 *   receives from  StatusReceiver
 *   delegates to   MapRenderer
 *   displays via   MapScreen
 *   triggers       NotificationHandler
 *   creates        CleaningRegion (UC-10)
 */
public class AppController {

    /** Currently known robot operating mode. UC-04 postconditions, FR-14. */
    private String currentMode;

    /** Reference to CommandSender — delegates all outgoing cloud commands. */
    private CommandSender commandSender;

    /** Reference to StatusReceiver — receives notification after each status update. */
    private StatusReceiver statusReceiver;

    /** Reference to MapRenderer — delegates map and voice status rendering. */
    private MapRenderer mapRenderer;

    /** Reference to MapScreen — instructs display of map, status, errors. */
    private MapScreen mapScreen;

    /** Reference to NotificationHandler — triggers push notifications. */
    private NotificationHandler notificationHandler;

    /** Reference to VoiceCommandStatus — read during UC-13 rendering. */
    private VoiceCommandStatus voiceCommandStatus;

    /** Reference to SlamMap — passed to MapRenderer during rendering. */
    private SlamMap slamMap;

    /** Reference to RobotStatus — passed to MapRenderer during rendering. */
    private RobotStatus robotStatus;

    // ── Constructor ────────────────────────────────────────────────────────

    /**
     * Create AppController with all required collaborators.
     * All dependencies injected at construction — wired in UCClusterDemonstrator.
     */
    public AppController(CommandSender commandSender,
                         StatusReceiver statusReceiver,
                         MapRenderer mapRenderer,
                         MapScreen mapScreen,
                         NotificationHandler notificationHandler,
                         VoiceCommandStatus voiceCommandStatus,
                         SlamMap slamMap,
                         RobotStatus robotStatus) {
        this.commandSender = commandSender;
        this.statusReceiver = statusReceiver;
        this.mapRenderer = mapRenderer;
        this.mapScreen = mapScreen;
        this.notificationHandler = notificationHandler;
        this.voiceCommandStatus = voiceCommandStatus;
        this.slamMap = slamMap;
        this.robotStatus = robotStatus;
        this.currentMode = "DOCKED";
    }

    // ── Methods derived from sequence diagram (Step 3.3) ──────────────────

    /**
     * Handle "Start" command from CommandInput.
     * Delegates to CommandSender to send start_auto to cloud.
     * UC-04 step 2: AC -> CS : sendCommand("start_auto").
     */
    public void onStartCommand() {
        System.out.println("[AppController] onStartCommand() — delegating to CommandSender.");
        commandSender.sendCommand("start_auto");
    }

    /**
     * Handle "Pause" command from CommandInput.
     * UC-05 step 2: AC -> CS : sendCommand("pause").
     */
    public void onPauseCommand() {
        System.out.println("[AppController] onPauseCommand() — delegating to CommandSender.");
        commandSender.sendCommand("pause");
    }

    /**
     * Handle "Resume" command from CommandInput.
     * UC-06 step 2: AC -> CS : sendCommand("resume").
     */
    public void onResumeCommand() {
        System.out.println("[AppController] onResumeCommand() — delegating to CommandSender.");
        commandSender.sendCommand("resume");
    }

    /**
     * Handle "Home" command from CommandInput.
     * UC-07 step 2: AC -> CS : sendCommand("return_home").
     */
    public void onHomeCommand() {
        System.out.println("[AppController] onHomeCommand() — delegating to CommandSender.");
        commandSender.sendCommand("return_home");
    }

    /**
     * Handle successful command acknowledgement from CommandSender.
     * Updates current mode and shows status on MapScreen.
     * UC-04 success branch: CS --> AC : onCommandSuccess("AUTO_MODE").
     */
    public void onCommandSuccess(String mode) {
        this.currentMode = mode;
        System.out.println("[AppController] Command success — mode: " + mode);
        mapScreen.showStatus(mode.replace("_", " "));

        // Simulate first status update after success
        statusReceiver.pushStatusUpdate("{simulated}");
    }

    /**
     * Handle command failure from CommandSender.
     * Shows error on MapScreen (NFR-08 — within 3 seconds).
     * UC-04 alt branches: CS --> AC : onCommandFailed(reason).
     */
    public void onCommandFailed(String reason) {
        System.out.println("[AppController] Command failed: " + reason);
        mapScreen.showError(reason);
    }

    /**
     * Called by StatusReceiver after all entity objects are updated.
     * Triggers MapRenderer to re-render the map and voice status.
     * UC-04 loop: SR --> AC : onStatusReceived().
     */
    public void onStatusReceived() {
        System.out.println("[AppController] Status received — triggering render.");

        // UC-04 loop: AC -> MR : renderMap(slamMap, robotStatus)
        String renderedMap = mapRenderer.renderMap(slamMap, robotStatus);
        mapScreen.displayMap(renderedMap);
        mapScreen.showStatus("Auto Mode — Cleaning");

        // UC-13: AC -> MR : renderVoiceStatus(voiceCommandStatus)
        String voiceRendered = mapRenderer.renderVoiceStatus(voiceCommandStatus);
        mapScreen.displayVoiceStatus(voiceRendered);
    }

    /**
     * Handle room mode selection from CommandInput.
     * Delegates to CommandSender with selected roomId.
     * UC-09 step 4: AC -> CS : sendRoomCommand(roomId).
     */
    public void onRoomModeSelected(String roomId) {
        System.out.println("[AppController] Room mode selected: " + roomId);
        commandSender.sendRoomCommand(roomId);
    }

    /**
     * Handle region definition from CommandInput.
     * Creates a CleaningRegion and delegates rendering + command.
     * UC-10 step 5: AppController creates CleaningRegion.
     */
    public void onRegionDefined(double[] coordinates) {
        System.out.println("[AppController] Region defined by user.");
        CleaningRegion region = new CleaningRegion(coordinates, "Region 1");
        mapRenderer.setCleaningRegion(region);
        String rendered = mapRenderer.renderRegion(region);
        mapScreen.displayMap(rendered);
        commandSender.sendRegionCommand(coordinates);
    }

    /**
     * Trigger a push notification via NotificationHandler.
     * Called on job completion (UC-07) or error (UC-04).
     * UC-14 step 2: AC -> NH : showNotification(type, message).
     */
    public void triggerNotification(String type, String message) {
        notificationHandler.showNotification(type, message);
    }

    /** Returns current robot mode. */
    public String getCurrentMode() {
        return currentMode;
    }
}
