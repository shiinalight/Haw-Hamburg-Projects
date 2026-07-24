package class_model;

/**
 * «control» BaseMapLayer — Decorator Pattern Concrete Component
 *
 * Decorator Pattern (Group 2) — Lab 4.
 *
 * The base map renderer — renders the SLAM map rooms, obstacles,
 * and robot position. This is the core layer that decorators wrap.
 *
 * Equivalent to Espresso in the Starbuzz example.
 *
 * Related FRs: FR-08, FR-09, FR-13
 *
 * @author Nooshin Pourkamali, Danny Gouda
 */
public class BaseMapLayer implements IMapLayer {

    /** SlamMap data to render — rooms, obstacles. FR-08, FR-09. */
    private SlamMap slamMap;

    /** RobotStatus for position rendering. FR-13. */
    private RobotStatus robotStatus;

    // ── Constructor ────────────────────────────────────────────────────────

    /**
     * Create base map layer with required data sources.
     */
    public BaseMapLayer(SlamMap slamMap, RobotStatus robotStatus) {
        this.slamMap = slamMap;
        this.robotStatus = robotStatus;
    }

    // ── IMapLayer implementation ───────────────────────────────────────────

    /**
     * Render the base SLAM map with robot position.
     * This is the foundation — decorators add on top of this.
     */
    @Override
    public String render() {
        double[] pos = robotStatus.getPosition();
        int rooms = slamMap.getRooms().size();
        String result = "BASE_MAP[rooms=" + rooms
            + ", robot=(" + pos[0] + "," + pos[1] + ")"
            + ", battery=" + robotStatus.getBattery() + "%]";
        System.out.println("[BaseMapLayer] Rendering: " + result);
        return result;
    }

    @Override
    public String getDescription() {
        return "Base SLAM Map";
    }
}
