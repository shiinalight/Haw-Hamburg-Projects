/**
 * «boundary» StatusReceiver
 *
 * Responsibility (D — Doing):
 *   Receive status push updates from Cloud Service at intervals not exceeding
 *   5 seconds (NFR-03). Parse incoming JSON. Update entity objects:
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

    /** Back-reference to AppController — callback after each status update.
     *  UC-08 step 2, UC-13 step 5. */
    private AppController appController;

    /** Reference to RobotStatus — updated with mode, battery, position, error on each poll.
     *  FR-13, FR-14; UC-08 steps 4–5. */
    private RobotStatus robotStatus;

    /** Reference to SlamMap — updated with map cells, rooms, obstacles on each poll.
     *  FR-08, FR-09; UC-08 steps 2–3. */
    private SlamMap slamMap;

    /** Reference to VoiceCommandStatus — updated with last command and timestamp on each poll.
     *  FR-16; UC-13 steps 5–6. */
    private VoiceCommandStatus voiceCommandStatus;

}
