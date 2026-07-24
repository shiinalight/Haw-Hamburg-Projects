package client;

/** Decorator adding region overlay metadata on top of base map layer. */
public class PatternRegionDecorator extends PatternMapLayerDecorator {

    private final PatternCleaningRegion region;

    public PatternRegionDecorator(PatternMapLayer wrapped, PatternCleaningRegion region) {
        super(wrapped);
        this.region = region;
    }

    @Override
    public String render() {
        int points = region.getBoundary() == null ? 0 : region.getBoundary().length / 2;
        return wrapped.render() + " + REGION_BOUNDARY[" + region.getRegionName() + ", points=" + points + "]";
    }

    @Override
    public String getDescription() {
        return wrapped.getDescription() + " -> PatternRegionDecorator(" + region.getRegionName() + ")";
    }
}
