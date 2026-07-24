/**
 * «control» MapRenderer
 *
 * Responsibility (D — Doing):
 *   Read entity objects and render SLAM map with rooms, obstacles, robot
 *   position, and voice command status into a displayable map.
 *   Derived from: UC-08 steps 2–6 (render rooms FR-09, position FR-13,
 *   status FR-14), UC-13 step 6 (render voice command FR-16).
 *
 * Related FRs:  FR-08, FR-09, FR-13, FR-16
 *
 * Associations:
 *   reads from  SlamMap
 *   reads from  RobotStatus
 *   reads from  VoiceCommandStatus
 *   renders for AppController → MapScreen
 */
public class MapRenderer {

    /** Reference to SlamMap — reads rooms and obstacles for rendering.
     *  FR-08, FR-09; UC-08 steps 2–3. */
    private SlamMap slamMap;

    /** Reference to RobotStatus — reads robot position and mode for rendering.
     *  FR-13; UC-08 step 4. */
    private RobotStatus robotStatus;

    /** Reference to VoiceCommandStatus — reads last voice command for inline display.
     *  FR-16; UC-13 step 6. */
    private VoiceCommandStatus voiceCommandStatus;

}
