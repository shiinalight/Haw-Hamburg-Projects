package class_model;

import java.util.ArrayList;
import java.util.List;

/**
 * «entity» SlamMap
 *
 * Responsibility (K — Knowing):
 *   Hold the current SLAM map data received from the robot firmware via
 *   the cloud status update. Stores room segments, obstacle positions,
 *   and map grid cells. Provides getter methods for MapRenderer.
 *
 * Related FRs:  FR-08, FR-09
 * Related NFRs: NFR-03, NFR-06
 *
 * Associations:
 *   contains    RoomSegment (list)
 *   updated by  StatusReceiver
 *   read by     MapRenderer
 */
public class SlamMap {

    /** List of auto-generated room segments identified by SLAM. FR-09. */
    private List<RoomSegment> roomSegments;

    /** List of obstacle positions detected during cleaning. FR-08. */
    private List<double[]> obstacles;

    /** Timestamp of last map update received from robot. NFR-03. */
    private String lastUpdated;

    // ── Constructor ────────────────────────────────────────────────────────

    /** Default constructor — initialises empty map. */
    public SlamMap() {
        this.roomSegments = new ArrayList<>();
        this.obstacles = new ArrayList<>();
        this.lastUpdated = null;
    }

    // ── Methods derived from sequence diagram (Step 3.3) ──────────────────

    /**
     * Update map data from incoming cloud status JSON.
     * Called by StatusReceiver on every status update (NFR-03).
     * UC-04 loop step, SR -> SM call in sequence diagram.
     */
    public void update(List<RoomSegment> rooms, List<double[]> obstacles, String timestamp) {
        this.roomSegments = rooms;
        this.obstacles = obstacles;
        this.lastUpdated = timestamp;
    }

    /**
     * Returns list of auto-generated room segments.
     * Called by MapRenderer to render rooms on map (FR-09).
     * UC-04 loop: MR -> SM : getRooms() call in sequence diagram.
     */
    public List<RoomSegment> getRooms() {
        return roomSegments;
    }

    /**
     * Returns list of obstacle positions.
     * Called by MapRenderer to render obstacles on map (FR-08).
     */
    public List<double[]> getObstacles() {
        return obstacles;
    }

    /**
     * Returns timestamp of last map update.
     * Used by MapScreen to show data freshness (NFR-06).
     */
    public String getLastUpdated() {
        return lastUpdated;
    }
}
