/**
 * UCClusterDemonstrator — main bootstrapper
 *
 * Instantiates and wires all domain model objects for the UC cluster
 * demonstrator (UC-04, UC-05, UC-06, UC-07, UC-08, UC-09, UC-10,
 * UC-13, UC-14).
 *
 * Object creation order follows the dependency graph:
 *   1. Entity objects first (no dependencies)
 *   2. Boundary output objects (MapScreen, NotificationHandler)
 *   3. Control objects (MapRenderer — depends on entities)
 *   4. Boundary input/communication objects (StatusReceiver, CommandSender)
 *   5. Central controller (AppController — depends on everything)
 *   6. Wire back-references
 *   7. Launch CommandInput to start the demonstrator
 *
 * Lab 3 Step 3 — finalize requirement:
 *   "add a main() that bootstraps your final UCcluster_demonstrator"
 *
 * Team A — Robot App
 * Authors: Nooshin Pourkamali (@Npourkama), Danny Gouda (@DannyG32)
 */
public class UCClusterDemonstrator {

    public static void main(String[] args) {

        System.out.println("=== UC Cluster Demonstrator — Robot App (Team A) ===");
        System.out.println("Covers: UC-04, UC-05, UC-06, UC-07, UC-08, UC-09, UC-10, UC-13, UC-14");
        System.out.println();

        // ── Step 1: Create entity objects (data holders — no dependencies) ──
        System.out.println("--- Initialising entity objects ---");
        RobotStatus robotStatus = new RobotStatus();
        SlamMap slamMap = new SlamMap();
        VoiceCommandStatus voiceCommandStatus = new VoiceCommandStatus();
        System.out.println("RobotStatus, SlamMap, VoiceCommandStatus created.");

        // ── Step 2: Create boundary output objects ──────────────────────────
        System.out.println();
        System.out.println("--- Initialising boundary output objects ---");
        MapScreen mapScreen = new MapScreen();
        NotificationHandler notificationHandler = new NotificationHandler();
        System.out.println("MapScreen, NotificationHandler created.");

        // ── Step 3: Create control objects (depend on entities) ─────────────
        System.out.println();
        System.out.println("--- Initialising control objects ---");
        MapRenderer mapRenderer = new MapRenderer(slamMap, robotStatus, voiceCommandStatus);
        System.out.println("MapRenderer created.");

        // ── Step 4: Create boundary communication objects ───────────────────
        System.out.println();
        System.out.println("--- Initialising boundary communication objects ---");
        StatusReceiver statusReceiver = new StatusReceiver(
            robotStatus, slamMap, voiceCommandStatus);
        CommandSender commandSender = new CommandSender(
            "https://api.robotapp.cloud/v1");
        System.out.println("StatusReceiver, CommandSender created.");

        // ── Step 5: Create central controller (depends on everything) ───────
        System.out.println();
        System.out.println("--- Initialising AppController ---");
        AppController appController = new AppController(
            commandSender,
            statusReceiver,
            mapRenderer,
            mapScreen,
            notificationHandler,
            voiceCommandStatus,
            slamMap,
            robotStatus
        );
        System.out.println("AppController created.");

        // ── Step 6: Wire back-references ────────────────────────────────────
        System.out.println();
        System.out.println("--- Wiring back-references ---");
        statusReceiver.setAppController(appController);
        commandSender.setAppController(appController);
        System.out.println("Back-references wired.");

        // ── Step 7: Launch CommandInput — start the demonstrator ────────────
        System.out.println();
        System.out.println("--- Launching UC Cluster Demonstrator ---");
        System.out.println();
        CommandInput commandInput = new CommandInput(appController);

        // Demonstrate UC-04: StartAutoMode
        System.out.println("=== UC-04: StartAutoMode ===");
        commandInput.onStartCommand();

        System.out.println();

        // Demonstrate UC-05: PauseOperation
        System.out.println("=== UC-05: PauseOperation ===");
        commandInput.onPauseCommand();

        System.out.println();

        // Demonstrate UC-06: ResumeOperation
        System.out.println("=== UC-06: ResumeOperation ===");
        commandInput.onResumeCommand();

        System.out.println();

        // Demonstrate UC-09: StartRoomMode
        System.out.println("=== UC-09: StartRoomMode ===");
        commandInput.onRoomSelected("r1");

        System.out.println();

        // Demonstrate UC-10: DefineCleaningRegion
        System.out.println("=== UC-10: DefineCleaningRegion ===");
        commandInput.onRegionDrawn(new double[]{1.0, 1.0, 3.0, 1.0, 3.0, 3.0, 1.0, 3.0});

        System.out.println();

        // Demonstrate UC-07: ReturnToHome + UC-14: Notification
        System.out.println("=== UC-07: ReturnToHome + UC-14: Notification ===");
        commandInput.onHomeCommand();
        appController.triggerNotification("JOB_COMPLETE",
            "Cleaning complete — robot docked.");

        System.out.println();
        System.out.println("=== UC Cluster Demonstrator complete. ===");
    }
}
