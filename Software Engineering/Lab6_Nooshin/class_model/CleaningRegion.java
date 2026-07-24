package class_model;

/**
 * «entity» CleaningRegion
 *
 * Responsibility (K — Knowing):
 *   Hold a user-defined custom cleaning region boundary drawn on the map.
 *   Created by AppController when the user finishes drawing (UC-10 step 5).
 *   Read by MapRenderer to draw the boundary on the map screen.
 *
 * Related FRs:  FR-11
 *
 * Associations:
 *   created by  AppController
 *   read by     MapRenderer
 */
public class CleaningRegion {

    /** Unique identifier for this region. FR-11. */
    private String regionId;

    /** User-defined name (e.g. "Region 1", "Behind sofa"). FR-11. */
    private String regionName;

    /** Coordinate pairs defining the boundary drawn by user. FR-11. */
    private double[] boundaryCoordinates;

    // ── Constructor ────────────────────────────────────────────────────────

    /**
     * Create a cleaning region with boundary coordinates and name.
     * Called by AppController.onRegionDefined() — UC-10 step 5.
     */
    public CleaningRegion(double[] boundaryCoordinates, String regionName) {
        this.regionId = "region_" + System.currentTimeMillis();
        this.regionName = regionName;
        this.boundaryCoordinates = boundaryCoordinates;
    }

    // ── Methods derived from sequence diagram (Step 3.3) ──────────────────

    /**
     * Returns boundary coordinates for rendering on map.
     * Called by MapRenderer.renderRegion() — UC-10 step 6.
     */
    public double[] getBoundary() {
        return boundaryCoordinates;
    }

    /** Returns region name for display. */
    public String getRegionName() {
        return regionName;
    }

    /** Returns region identifier. */
    public String getRegionId() {
        return regionId;
    }

    /** Sets a new user-defined name for this region. */
    public void setRegionName(String name) {
        this.regionName = name;
    }
}
