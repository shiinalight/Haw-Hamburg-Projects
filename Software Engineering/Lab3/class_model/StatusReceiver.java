import java.util.ArrayList;
import java.util.List;

/**
 * «boundary» StatusReceiver
 *
 * Responsibility (D — Doing):
 *   Receive status push updates from Cloud Service at intervals not exceeding
 *   5 seconds (NFR-03). Parse incoming data. Update entity objects:
 *   RobotStatus (mode, battery, position, error — FR-14),
 *   SlamMap (map cells, rooms, obstacles — FR-08, FR-09),
 *   VoiceCommandStatus (lastCommand, timestamp — FR-16).
 *   Notify AppController after each update.
 *   Derived from: UC-08 steps 1–2, UC-13 steps 5–6.
 *
 * Related FRs:  FR-08, FR-09, FR-13, FR-14, FR-16
 * Related NFRs: NFR-03
 *
 * Associations:
 *   updates   RobotStatus
 *   updates   SlamMap
 *   updates   VoiceCommandStatus
 *   notifies  AppController
 */
public class StatusReceiver {

    /** Reference to RobotStatus entity — updates on each status push. FR-14. */
    private RobotStatus robotStatus;

    /** Reference to SlamMap entity — updates map data on each status push. FR-08. */
    private SlamMap slamMap;

    /** Reference to VoiceCommandStatus entity — updates voice field. FR-16. */
    private VoiceCommandStatus voiceCommandStatus;

    /** Back-reference to AppController — callback after each update. */
    private AppController appController;

    // ── Constructor ────────────────────────────────────────────────────────

    /**
     * Create StatusReceiver with references to all entity objects it updates.
     * UC-08 step 1 — wired during bootstrapping in UCClusterDemonstrator.
     */
    public StatusReceiver(RobotStatus robotStatus, SlamMap slamMap,
                          VoiceCommandStatus voiceCommandStatus) {
        this.robotStatus = robotStatus;
        this.slamMap = slamMap;
        this.voiceCommandStatus = voiceCommandStatus;
    }

    /** Set back-reference to AppController for notification callback. */
    public void setAppController(AppController ac) {
        this.appController = ac;
    }

    // ── Methods derived from sequence diagram (Step 3.3) ──────────────────

    /**
     * Receive and parse a status update from Cloud Service.
     * Simulates receiving JSON payload from cloud push.
     * UC-04 loop: Cloud -> SR : pushStatusUpdate(statusJSON).
     * UC-13 step 5: Robot sends status with lastVoiceCmd field.
     *
     * In a real system statusJSON would be parsed from HTTP/WebSocket push.
     * Here simulated as a formatted string for the demonstrator.
     */
    public void pushStatusUpdate(String statusJSON) {
        System.out.println("[StatusReceiver] Received status update from cloud.");

        // Parse and update RobotStatus
        // UC-04 loop: SR -> RS : update(mode, battery, posX, posY, error)
        robotStatus.update("AUTO_MODE", 75, 2.5, 3.1, null);
        System.out.println("[StatusReceiver] RobotStatus updated.");

        // Parse and update SlamMap
        // UC-04 loop: SR -> SM : update(mapCells, rooms, obstacles)
        List<RoomSegment> rooms = new ArrayList<>();
        rooms.add(new RoomSegment("r1", "Living Room", new double[]{0,0,5,0,5,4,0,4}));
        slamMap.update(rooms, new ArrayList<>(),
            java.time.LocalDateTime.now().toString());
        System.out.println("[StatusReceiver] SlamMap updated.");

        // Parse and update VoiceCommandStatus (unique feature — no cloud processing)
        // UC-13 step 6: SR -> VCS : update("start cleaning", "14:32")
        voiceCommandStatus.update("start cleaning", "14:32");
        System.out.println("[StatusReceiver] VoiceCommandStatus updated (passive — robot processed on-board).");

        // Notify AppController
        // UC-04 loop: SR --> AC : onStatusReceived()
        onStatusReceived();
    }

    /**
     * Notify AppController that all entity objects have been updated.
     * AppController will then trigger MapRenderer.
     * UC-04 loop: SR --> AC : onStatusReceived().
     */
    public void onStatusReceived() {
        if (appController != null) {
            appController.onStatusReceived();
        }
    }
}
