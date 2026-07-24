/**
 * «entity» RobotStatus
 *
 * Responsibility (K — Knowing):
 *   Hold current robot operating state received in each status update
 *   from Cloud Service via StatusReceiver.
 *   Provides data so MapRenderer can render robot position (FR-13)
 *   and display mode/battery/errors (FR-14).
 *   Derived from: UC-08 steps 4–5, UC-04 postconditions.
 *
 * Related FRs:  FR-13, FR-14
 * Related NFRs: NFR-03
 *
 * Associations:
 *   updated by  StatusReceiver
 *   read by     MapRenderer
 */
public class RobotStatus {

    /** Current operating mode — e.g. AUTO_MODE, PAUSED, RETURNING, DOCKED.
     *  FR-14; UC-04 postconditions, UC-08 step 5. */
    private String mode;

    /** Battery charge percentage.
     *  FR-14; UC-08 step 5, UC-05 postconditions. */
    private int batteryLevel;

    /** Robot X coordinate on SLAM map.
     *  FR-13; UC-08 step 4, UC-07 step 4. */
    private double positionX;

    /** Robot Y coordinate on SLAM map.
     *  FR-13; UC-08 step 4, UC-07 step 4. */
    private double positionY;

    /** Active error message — null if no error.
     *  FR-14, NFR-08; UC-04 extensions 3a/3b/3c. */
    private String activeError;

}
