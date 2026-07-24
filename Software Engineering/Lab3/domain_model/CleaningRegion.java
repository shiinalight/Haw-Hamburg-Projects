/**
 * «entity» CleaningRegion
 *
 * Responsibility (K — Knowing):
 *   Hold boundary coordinates and name for a user-drawn custom cleaning
 *   region. Created by AppController when user draws a boundary on the map
 *   (UC-10 step 3). Passed to CommandSender to send region command (UC-10
 *   step 4).
 *   Derived from: UC-10 steps 2–4, FR-11.
 *
 * Related FRs:  FR-11
 *
 * Associations:
 *   created by  AppController (UC-10 step 3)
 */
public class CleaningRegion {

    /** Unique identifier for the user-drawn cleaning region.
     *  FR-11; UC-10 step 3. */
    private String regionId;

    /** Human-readable label for the region.
     *  FR-11; UC-10 step 3. */
    private String regionName;

    /** User-drawn polygon boundary coordinates sent to cloud via CommandSender.
     *  FR-11; UC-10 steps 2–4. */
    private double[] boundaryCoordinates;

}
