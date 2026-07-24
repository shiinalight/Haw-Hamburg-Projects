package class_model;

/**
 * «control» MapLayerDecorator — Abstract Decorator
 *
 * Decorator Pattern (Group 2) — Lab 4.
 *
 * Abstract base for all map layer decorators. Wraps an IMapLayer
 * and delegates render() and getDescription() to it by default.
 * Concrete decorators override these to add their own rendering.
 *
 * Equivalent to CondimentDecorator in the Starbuzz example.
 *
 * @author Nooshin Pourkamali, Danny Gouda
 */
public abstract class MapLayerDecorator implements IMapLayer {

    /** The wrapped layer — base map or another decorator. */
    protected IMapLayer wrappedLayer;

    /**
     * Wrap the given layer — constructor used by all concrete decorators.
     */
    public MapLayerDecorator(IMapLayer layer) {
        this.wrappedLayer = layer;
    }

    /**
     * Default: delegate render to wrapped layer.
     * Concrete decorators call super.render() then add their own output.
     */
    @Override
    public String render() {
        return wrappedLayer.render();
    }

    /**
     * Default: delegate description to wrapped layer.
     * Concrete decorators append their own description.
     */
    @Override
    public String getDescription() {
        return wrappedLayer.getDescription();
    }
}
