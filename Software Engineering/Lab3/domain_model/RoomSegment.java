/**
 * «entity» RoomSegment
 *
 * Responsibility (K — Knowing):
 *   Hold identifier, name, and boundary coordinates for one auto-generated
 *   room segment on the SLAM map.
 *   Used by MapRenderer to render room segments on map (FR-09) and by
 *   AppController to send room mode command to CommandSender (FR-10).
 *   Derived from: UC-09 steps 2–3, UC-08 step 3.
 *
 * Related FRs:  FR-09, FR-10
 *
 * Associations:
 *   contained in  SlamMap (0..*)
 */
public class RoomSegment {

    /** Unique identifier for the auto-generated room segment.
     *  FR-09, FR-10; UC-09 step 3 (captured roomId). */
    private String roomId;

    /** Human-readable label for the room displayed on map.
     *  FR-09; UC-09 step 2 (user taps room on map). */
    private String roomName;

    /** Polygon coordinates defining the room boundary on the SLAM map.
     *  FR-09; UC-09 preconditions. */
    private double[] boundaryCoordinates;

}
