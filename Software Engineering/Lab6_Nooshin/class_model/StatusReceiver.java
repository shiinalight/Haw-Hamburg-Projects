package class_model;

import java.util.ArrayList;
import java.util.List;


/**
 * «boundary» StatusReceiver
 *
 * Updated for Lab 4 — Observer Pattern.
 *
 * Now calls RobotStatus.update() which automatically notifies
 * all registered observers (MapScreen, NotificationHandler).
 * StatusReceiver no longer needs to know who observes — RobotStatus
 * handles that. This reduces coupling significantly vs Lab 3.
 *
 * Related FRs: FR-08, FR-09, FR-13, FR-14, FR-16
 * Related NFRs: NFR-03
 *
 * @author Nooshin Pourkamali, Danny Gouda
 */
public class StatusReceiver {

    private RobotStatus robotStatus;
    private SlamMap slamMap;
    private VoiceCommandStatus voiceCommandStatus;
    private AppController appController;

    // ── Constructor ────────────────────────────────────────────────────────

    public StatusReceiver(RobotStatus robotStatus, SlamMap slamMap,
                          VoiceCommandStatus voiceCommandStatus) {
        this.robotStatus = robotStatus;
        this.slamMap = slamMap;
        this.voiceCommandStatus = voiceCommandStatus;
    }

    public void setAppController(AppController ac) {
        this.appController = ac;
    }

    // ── Status update ──────────────────────────────────────────────────────

    /**
     * Receive status update from cloud. Parse and update entities.
     * RobotStatus.update() automatically notifies all observers —
     * no manual calls to AppController, MapScreen etc. needed.
     */
    public void pushStatusUpdate(/*String statusJSON*/) {
        System.out.println("[StatusReceiver] Status update received.");

        // Update RobotStatus — this triggers Observer notification automatically
        robotStatus.update("AUTO_MODE", 75, 2.5, 3.1, null);
        // ^ MapScreen and NotificationHandler are automatically notified here

        // Update SlamMap
        List<RoomSegment> rooms = new ArrayList<>();
        rooms.add(new RoomSegment("r1", "Living Room",
            new double[]{0,0,5,0,5,4,0,4}));
        slamMap.update(rooms, new ArrayList<>(),
            java.time.LocalDateTime.now().toString());
        System.out.println("[StatusReceiver] SlamMap updated.");

        // Update VoiceCommandStatus (unique feature — no cloud)
        voiceCommandStatus.update("start cleaning", "14:32");
        System.out.println("[StatusReceiver] VoiceCommandStatus updated "
            + "(passive — robot on-board processing).");

        // Notify AppController for map rendering
        this.onStatusReceived();
    }

    private void onStatusReceived() {
        if (appController != null) {
            appController.onStatusReceived();
        }
    }
}
