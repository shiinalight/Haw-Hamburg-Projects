package client;

/** Abstract decorator layer for distributed app-side map overlays. */
public abstract class PatternMapLayerDecorator implements PatternMapLayer {

    protected final PatternMapLayer wrapped;

    protected PatternMapLayerDecorator(PatternMapLayer wrapped) {
        this.wrapped = wrapped;
    }

    @Override
    public String render() {
        return wrapped.render();
    }

    @Override
    public String getDescription() {
        return wrapped.getDescription();
    }
}
