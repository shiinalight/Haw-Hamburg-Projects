package class_model;

/**
 * 
 * «entity» RoomSegment
 *
 * Responsibility (K — Knowing):
 *   Hold data for a single auto-generated room segment from the SLAM map.
 *   Created by SlamMap when the robot identifies a distinct room area.
 *
 * Related FRs:  FR-09, FR-10
 *
 * Associations:
 *   contained by  SlamMap
 *   read by       MapRenderer
 */
public class RoomSegment {

    /** Unique identifier for this room segment. FR-09. */
    private String roomId;

    /** Auto-generated name (e.g. "Living Room", "Kitchen"). FR-09. */
    private String roomName;

    /** List of coordinate pairs defining the room boundary. FR-09. */
    private double[] boundaryCoordinates;

    /** Area of the room in square metres. FR-09. */
    private double area;

    // ── Constructor ────────────────────────────────────────────────────────

    /**
     * Create a room segment with given ID, name and boundary.
     * UC-08 step 2 — rooms created when SLAM map data is parsed.
     */
    public RoomSegment(String roomId, String roomName, double[] boundaryCoordinates) {
        this.roomId = roomId;
        this.roomName = roomName;
        this.boundaryCoordinates = boundaryCoordinates;
        this.area = 0.0;
    }

    // ── Methods ────────────────────────────────────────────────────────────

    /** Returns room identifier. */
    public String getRoomId() {
        return roomId;
    }

    /** Returns room name for display on map screen. FR-09. */
    public String getRoomName() {
        return roomName;
    }

    /** Returns boundary coordinates for rendering on map. */
    public double[] getBoundaryCoordinates() {
        return boundaryCoordinates;
    }

    /** Returns room area in m². */
    public double getArea() {
        return area;
    }

    /** Sets area — updated when SLAM map refines room boundaries. */
    public void setArea(double area) {
        this.area = area;
    }
}
