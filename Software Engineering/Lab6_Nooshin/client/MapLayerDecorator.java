package client;

/**
 * Decorator base class for map layers.
 */
public abstract class MapLayerDecorator implements IMapLayer {

    protected final IMapLayer wrappedLayer;

    protected MapLayerDecorator(IMapLayer wrappedLayer) {
        this.wrappedLayer = wrappedLayer;
    }

    @Override
    public String render() {
        return wrappedLayer.render();
    }

    @Override
    public String getDescription() {
        return wrappedLayer.getDescription();
    }
}
