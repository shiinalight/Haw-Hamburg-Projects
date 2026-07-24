package class_model;

/**
 * «control» AppController — Singleton
 *
 * Singleton Pattern (Group 3) — Lab 4.
 *
 * There must be exactly ONE AppController in the app — it is the
 * central coordinator for the entire UC cluster. Two instances
 * would cause duplicate commands and inconsistent state.
 *
 * Uses static initialisation (thread-safe, simplest form).
 * Access via AppController.getInstance().
 *
 * Lab sheet: "Singleton: Which are classes with max. one instance?
 * App: Display" — AppController is the coordinator, equally critical.
 *
 * Related FRs: FR-04, FR-05, FR-06, FR-07, FR-10, FR-11, FR-14, FR-17
 * Related NFRs: NFR-02, NFR-07, NFR-08
 *
 * @author Nooshin Pourkamali, Danny Gouda
 */
public class AppController {

    // ── Singleton Pattern ──────────────────────────────────────────────────

    /** Single instance — created once, never again. */
    private static AppController uniqueInstance = null;

    /**
     * Private constructor — prevents direct instantiation.
     * Only getInstance() can create the AppController.
     */
    private AppController() {
        System.out.println("[AppController] Singleton instance created.");
    }

    /**
     * Returns the single AppController instance.
     * Creates it on first call; returns existing instance on all subsequent calls.
     * Thread-safe via synchronized.
     */
    public static synchronized AppController getInstance() {
        if (uniqueInstance == null) {
            uniqueInstance = new AppController();
        }
        return uniqueInstance;
    }

    // ── Collaborators (set after construction) ─────────────────────────────

    private CommandSender commandSender;
    private StatusReceiver statusReceiver;
    private MapRenderer mapRenderer;
    private MapScreen mapScreen;
    private NotificationHandler notificationHandler;
    private VoiceCommandStatus voiceCommandStatus;
    private SlamMap slamMap;
    private RobotStatus robotStatus;
    private String currentMode = "DOCKED";

    /** Wire all collaborators — called once from UCClusterDemonstrator. */
    public void init(CommandSender cs, StatusReceiver sr, MapRenderer mr,
                     MapScreen ms, NotificationHandler nh,
                     VoiceCommandStatus vcs, SlamMap sm, RobotStatus rs) {
        this.commandSender = cs;
        this.statusReceiver = sr;
        this.mapRenderer = mr;
        this.mapScreen = ms;
        this.notificationHandler = nh;
        this.voiceCommandStatus = vcs;
        this.slamMap = sm;
        this.robotStatus = rs;
        System.out.println("[AppController] Collaborators wired.");
    }

    // ── UC command methods ─────────────────────────────────────────────────

    /** UC-04: StartAutoMode */
    public void onStartCommand() {
        System.out.println("[AppController] onStartCommand()");
        commandSender.sendCommand("start_auto");
    }

    /** UC-05: PauseOperation */
    public void onPauseCommand() {
        System.out.println("[AppController] onPauseCommand()");
        commandSender.sendCommand("pause");
    }

    /** UC-06: ResumeOperation */
    public void onResumeCommand() {
        System.out.println("[AppController] onResumeCommand()");
        commandSender.sendCommand("resume");
    }

    /** UC-07: ReturnToHome */
    public void onHomeCommand() {
        System.out.println("[AppController] onHomeCommand()");
        commandSender.sendCommand("return_home");
    }

    /** Called by CommandSender on success. */
    public void onCommandSuccess(String mode) {
        this.currentMode = mode;
        System.out.println("[AppController] Command success: " + mode);
        mapScreen.showStatus(mode.replace("_", " "));
        statusReceiver.pushStatusUpdate(/*"{simulated}"*/);
    }

    /** Called by CommandSender on failure. NFR-08. */
    public void onCommandFailed(String reason) {
        System.out.println("[AppController] Command failed: " + reason);
        mapScreen.showError(reason);
    }

    /**
     * Called by StatusReceiver after entity objects updated.
     * Triggers Decorator-based map rendering.
     * UC-08: renders base map.
     * UC-13: renders voice status.
     */
    public void onStatusReceived() {
        System.out.println("[AppController] Status received — triggering render.");

        // Decorator Pattern: build map layer chain
        IMapLayer mapLayer = new BaseMapLayer(slamMap, robotStatus);
        // Additional decorators applied by onRoomModeSelected / onRegionDefined

        String renderedMap = mapLayer.render();
        mapScreen.displayMap(renderedMap);
        System.out.println("[AppController] Map layers: "
            + mapLayer.getDescription());

        // UC-13: voice status rendering
        String voiceRendered = mapRenderer.renderVoiceStatus(voiceCommandStatus);
        mapScreen.displayVoiceStatus(voiceRendered);
    }

    /**
     * UC-09: StartRoomMode — applies RoomSelectionDecorator.
     */
    public void onRoomModeSelected(String roomId) {
        System.out.println("[AppController] Room mode: " + roomId);
        RoomSegment room = new RoomSegment(roomId, "Selected Room",
            new double[]{0,0,5,0,5,4,0,4});

        // Decorator Pattern: decorate base map with room highlight
        IMapLayer mapLayer = new BaseMapLayer(slamMap, robotStatus);
        IMapLayer decoratedMap = new RoomSelectionDecorator(mapLayer, room);

        String rendered = decoratedMap.render();
        mapScreen.displayMap(rendered);
        System.out.println("[AppController] Map layers: "
            + decoratedMap.getDescription());

        commandSender.sendRoomCommand(roomId);
    }

    /**
     * UC-10: DefineCleaningRegion — applies RegionDecorator.
     */
    public void onRegionDefined(double[] coordinates) {
        System.out.println("[AppController] Region defined.");
        CleaningRegion region = new CleaningRegion(coordinates, "Region 1");

        // Decorator Pattern: decorate base map with region boundary
        IMapLayer mapLayer = new BaseMapLayer(slamMap, robotStatus);
        IMapLayer decoratedMap = new RegionDecorator(mapLayer, region);

        String rendered = decoratedMap.render();
        mapScreen.displayMap(rendered);
        System.out.println("[AppController] Map layers: "
            + decoratedMap.getDescription());

        commandSender.sendRegionCommand(coordinates);
    }

    /** UC-14: trigger push notification. */
    public void triggerNotification(String type, String message) {
        notificationHandler.showNotification(type, message);
    }

    public String getCurrentMode() { return currentMode; }
}
