package client;

/**
 * Decorator adding custom region metadata on top of base map layer.
 */
public class RegionDecorator extends MapLayerDecorator {

    private final CleaningRegion region;

    public RegionDecorator(IMapLayer wrappedLayer, CleaningRegion region) {
        super(wrappedLayer);
        this.region = region;
    }

    @Override
    public String render() {
        int points = region.getBoundary() == null ? 0 : region.getBoundary().length / 2;
        return wrappedLayer.render() + " + REGION_BOUNDARY[" + region.getRegionName() + ", points=" + points + "]";
    }

    @Override
    public String getDescription() {
        return wrappedLayer.getDescription() + " -> RegionDecorator(" + region.getRegionName() + ")";
    }
}
