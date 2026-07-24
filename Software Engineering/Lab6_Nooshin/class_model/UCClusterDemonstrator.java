package class_model;

/**
 * UCClusterDemonstrator — Lab 4 main bootstrapper
 *
 * Demonstrates three design patterns applied to the UC cluster:
 *
 * 1. OBSERVER (Group 1):
 *    RobotStatus is the observable subject.
 *    MapScreen and NotificationHandler are observers.
 *    When RobotStatus.update() is called, all observers are notified
 *    automatically — no manual callback chain needed.
 *
 * 2. DECORATOR (Group 2):
 *    IMapLayer is the component interface.
 *    BaseMapLayer is the concrete component (base SLAM map).
 *    RoomSelectionDecorator adds room highlights (UC-09).
 *    RegionDecorator adds region boundaries (UC-10).
 *    Decorators stack: BaseMap → RoomDecorator → RegionDecorator.
 *
 * 3. SINGLETON (Group 3):
 *    AppController.getInstance() ensures only one coordinator exists.
 *    Private constructor prevents direct instantiation.
 *
 * UC Cluster covered: UC-04, UC-05, UC-06, UC-07, UC-08,
 *                     UC-09, UC-10, UC-13, UC-14
 *
 * Team A — Robot App
 * Authors: Nooshin Pourkamali (@Npourkama), Danny Gouda (@DannyG32)
 */
public class UCClusterDemonstrator {

    public static void main(String[] args) {

        System.out.println("=== UC Cluster Demonstrator — Lab 4 (Design Patterns) ===");
        System.out.println("Patterns: Observer | Decorator | Singleton");
        System.out.println();

        // ── Step 1: Entity objects ──────────────────────────────────────────
        System.out.println("--- Initialising entity objects ---");
        RobotStatus robotStatus = new RobotStatus();
        SlamMap slamMap = new SlamMap();
        VoiceCommandStatus voiceCommandStatus = new VoiceCommandStatus();

        // ── Step 2: Observer Pattern — register observers ───────────────────
        System.out.println();
        System.out.println("--- Observer Pattern: registering observers on RobotStatus ---");
        MapScreen mapScreen = new MapScreen();
        NotificationHandler notificationHandler = new NotificationHandler();

        // MapScreen and NotificationHandler register as observers
        robotStatus.addObserver(mapScreen);
        robotStatus.addObserver(notificationHandler);
        // Now whenever robotStatus.update() is called, both are notified

        // ── Step 3: Control and boundary objects ────────────────────────────
        System.out.println();
        System.out.println("--- Initialising remaining objects ---");
        MapRenderer mapRenderer = new MapRenderer(slamMap, robotStatus,
            voiceCommandStatus);
        StatusReceiver statusReceiver = new StatusReceiver(robotStatus,
            slamMap, voiceCommandStatus);
        CommandSender commandSender = new CommandSender(
            "https://api.robotapp.cloud/v1");

        // ── Step 4: Singleton Pattern — get AppController instance ──────────
        System.out.println();
        System.out.println("--- Singleton Pattern: getting AppController instance ---");
        AppController appController = AppController.getInstance();
        // Calling getInstance() again returns same object:
        AppController appController2 = AppController.getInstance();
        System.out.println("[Singleton] Same instance? "
            + (appController == appController2)); // must print true

        // Wire collaborators
        appController.init(commandSender, statusReceiver, mapRenderer,
            mapScreen, notificationHandler, voiceCommandStatus,
            slamMap, robotStatus);

        // Wire back-references
        statusReceiver.setAppController(appController);
        commandSender.setAppController(appController);

        // Launch CommandInput
        CommandInput commandInput = new CommandInput(appController);

        System.out.println();
        System.out.println("=== Demonstrating UC Cluster with Design Patterns ===");
        System.out.println();

        // ── UC-04: StartAutoMode ────────────────────────────────────────────
        System.out.println("--- UC-04: StartAutoMode ---");
        System.out.println("Observer: RobotStatus notifies MapScreen + NotificationHandler");
        commandInput.onStartCommand();
        System.out.println();

        // ── UC-05: PauseOperation ───────────────────────────────────────────
        System.out.println("--- UC-05: PauseOperation ---");
        commandInput.onPauseCommand();
        System.out.println();

        // ── UC-06: ResumeOperation ──────────────────────────────────────────
        System.out.println("--- UC-06: ResumeOperation ---");
        commandInput.onResumeCommand();
        System.out.println();

        // ── UC-09: StartRoomMode — Decorator Pattern ────────────────────────
        System.out.println("--- UC-09: StartRoomMode ---");
        System.out.println("Decorator: BaseMapLayer + RoomSelectionDecorator");
        commandInput.onRoomSelected("r1");
        System.out.println();

        // ── UC-10: DefineCleaningRegion — Decorator Pattern ─────────────────
        System.out.println("--- UC-10: DefineCleaningRegion ---");
        System.out.println("Decorator: BaseMapLayer + RegionDecorator");
        commandInput.onRegionDrawn(
            new double[]{1.0, 1.0, 3.0, 1.0, 3.0, 3.0, 1.0, 3.0});
        System.out.println();

        // ── UC-09 + UC-10 stacked — showing decorator stacking ──────────────
        System.out.println("--- UC-09 + UC-10 stacked: Decorator chain ---");
        System.out.println("Decorator: BaseMapLayer + RoomSelectionDecorator"
            + " + RegionDecorator");
        RoomSegment room = new RoomSegment("r2", "Kitchen",
            new double[]{0,0,3,0,3,3,0,3});
        CleaningRegion region = new CleaningRegion(
            new double[]{0.5,0.5,2.5,0.5,2.5,2.5,0.5,2.5}, "Zone A");
        IMapLayer base = new BaseMapLayer(slamMap, robotStatus);
        IMapLayer withRoom = new RoomSelectionDecorator(base, room);
        IMapLayer withRoomAndRegion = new RegionDecorator(withRoom, region);
        System.out.println("[Demo] Rendering stacked map: "
            + withRoomAndRegion.render());
        System.out.println("[Demo] Layer description: "
            + withRoomAndRegion.getDescription());
        System.out.println();

        // ── UC-07: ReturnToHome — Observer fires NotificationHandler ─────────
        System.out.println("--- UC-07: ReturnToHome ---");
        System.out.println("Observer: DOCKED state triggers NotificationHandler");
        commandInput.onHomeCommand();
        // Simulate robot docking — Observer notifies NotificationHandler
        robotStatus.update("DOCKED", 45, 0.0, 0.0, null);
        System.out.println();

        // ── UC-13: VoiceCommandStatus — unique feature ───────────────────────
        System.out.println("--- UC-13: ViewVoiceCommandStatus (unique feature) ---");
        System.out.println("Voice processed on-board robot — no cloud.");
        System.out.println("App receives status passively via WIFI update.");
        System.out.println("[App] Last voice cmd: "
            + voiceCommandStatus.getLastCommand());
        System.out.println();

        System.out.println("=== Lab 4 UC Cluster Demonstrator complete. ===");
        System.out.println("Patterns demonstrated: Observer | Decorator | Singleton");
    }
}
