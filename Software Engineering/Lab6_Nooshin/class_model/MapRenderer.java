package class_model;

import java.util.List;

/**
 * «control» MapRenderer
 *
 * Responsibility (D — Doing):
 *   Read entity objects and render SLAM map with rooms, obstacles, robot
 *   position, voice command status, and cleaning regions into a displayable
 *   map representation.
 *   Derived from: UC-08 steps 2–6 (render rooms FR-09, position FR-13,
 *   status FR-14), UC-13 step 6 (render voice command FR-16),
 *   UC-10 step 6 (render cleaning region FR-11).
 *
 * OO Design: MapRenderer is the expert on rendering — it reads directly
 * from entity objects rather than going through AppController.
 * This keeps AppController decoupled from data formats (low coupling).
 *
 * Related FRs:  FR-08, FR-09, FR-11, FR-13, FR-16
 *
 * Associations:
 *   reads from  SlamMap
 *   reads from  RobotStatus
 *   reads from  VoiceCommandStatus
 *   reads from  CleaningRegion
 *   renders for AppController → MapScreen
 */
public class MapRenderer {

    /** Reference to SlamMap — reads rooms and obstacles for rendering. FR-08, FR-09. */
    private SlamMap slamMap;

    /** Reference to RobotStatus — reads robot position and mode. FR-13. */
    private RobotStatus robotStatus;

    /** Reference to VoiceCommandStatus — reads last voice command. FR-16. */
    private VoiceCommandStatus voiceCommandStatus;

    /**
     * Reference to CleaningRegion — reads user-drawn boundary to render on map.
     * FR-11; UC-10 step 6.
     * Added in Step 3 refinement — required by renderRegion() method.
     */
    private CleaningRegion cleaningRegion;

    // ── Constructor ────────────────────────────────────────────────────────

    /**
     * Create MapRenderer with references to all entity objects it reads.
     * Wired during bootstrapping in UCClusterDemonstrator.
     */
    public MapRenderer(SlamMap slamMap, RobotStatus robotStatus,
                       VoiceCommandStatus voiceCommandStatus) {
        this.slamMap = slamMap;
        this.robotStatus = robotStatus;
        this.voiceCommandStatus = voiceCommandStatus;
        this.cleaningRegion = null;
    }

    /** Set cleaning region reference when user defines one (UC-10). */
    public void setCleaningRegion(CleaningRegion region) {
        this.cleaningRegion = region;
    }

    // ── Methods derived from sequence diagram (Step 3.3) ──────────────────

    /**
     * Render full SLAM map with robot position for display.
     * Called by AppController after each status update.
     * UC-04 loop: AC -> MR : renderMap(slamMap, robotStatus).
     * Reads rooms from SlamMap and position from RobotStatus.
     * Returns rendered map string for MapScreen.
     */
    public String renderMap(SlamMap map, RobotStatus status) {
        // UC-04 loop: MR -> SM : getRooms()
        List<RoomSegment> rooms = map.getRooms();
        System.out.println("[MapRenderer] Rendering " + rooms.size() + " room(s).");

        // UC-04 loop: MR -> RS : getPosition()
        double[] position = status.getPosition();
        System.out.println("[MapRenderer] Robot position: ("
            + position[0] + ", " + position[1] + ")");

        String rendered = "MAP[rooms=" + rooms.size()
            + ", robotAt=(" + position[0] + "," + position[1] + ")"
            + ", battery=" + status.getBattery() + "%]";
        System.out.println("[MapRenderer] Map rendered: " + rendered);
        return rendered;
    }

    /**
     * Render voice command status for inline display on map screen.
     * Called by AppController after UC-13 status update.
     * UC-13 step 6: AC -> MR : renderVoiceStatus(voiceCommandStatus).
     * Reads last command from VoiceCommandStatus.
     */
    public String renderVoiceStatus(VoiceCommandStatus vcs) {
        // UC-13 step 7: MR -> VCS : getLastCommand()
        String lastCmd = vcs.getLastCommand();
        String rendered = "Last voice cmd: " + lastCmd;
        System.out.println("[MapRenderer] Voice status rendered: " + rendered);
        return rendered;
    }

    /**
     * Render user-defined cleaning region boundary on map.
     * Called by AppController after UC-10 region is defined.
     * UC-10 step 6: MapRenderer reads CleaningRegion boundary.
     */
    public String renderRegion(CleaningRegion region) {
        double[] boundary = region.getBoundary();
        String rendered = "REGION[" + region.getRegionName()
            + ", points=" + boundary.length / 2 + "]";
        System.out.println("[MapRenderer] Region rendered: " + rendered);
        return rendered;
    }
}
