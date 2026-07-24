package class_model;

/**
 * «control» RegionDecorator — Concrete Decorator
 *
 * Decorator Pattern (Group 2) — Lab 4.
 *
 * Adds a user-defined cleaning region boundary on top of the wrapped
 * map layer. Applied when the user draws a custom region (UC-10).
 *
 * Multiple regions can be stacked by wrapping additional
 * RegionDecorators — each adds its own boundary without touching
 * the base map or other decorators.
 *
 * Equivalent to Whip in the Starbuzz example.
 *
 * Related FRs: FR-11
 * Related UC: UC-10 DefineCleaningRegion
 *
 * @author Nooshin Pourkamali, Danny Gouda
 */
public class RegionDecorator extends MapLayerDecorator {

    /** The user-defined cleaning region to draw. FR-11. */
    private CleaningRegion region;

    // ── Constructor ────────────────────────────────────────────────────────

    /**
     * Wrap the given layer and add a region boundary.
     * UC-10 step 5: user confirms region → decorator applied.
     *
     * @param layer  the layer to decorate
     * @param region the user-defined cleaning region
     */
    public RegionDecorator(IMapLayer layer, CleaningRegion region) {
        super(layer);
        this.region = region;
    }

    // ── IMapLayer implementation ───────────────────────────────────────────

    /**
     * Render wrapped layer first, then add region boundary on top.
     * UC-10 step 6: app renders region boundary on map.
     */
    @Override
    public String render() {
        String baseRender = wrappedLayer.render();
        String regionLayer = " + REGION_BOUNDARY["
            + region.getRegionName()
            + ", points=" + region.getBoundary().length / 2 + "]";
        System.out.println("[RegionDecorator] Adding region: "
            + region.getRegionName());
        return baseRender + regionLayer;
    }

    @Override
    public String getDescription() {
        return wrappedLayer.getDescription()
            + " + Region(" + region.getRegionName() + ")";
    }
}
