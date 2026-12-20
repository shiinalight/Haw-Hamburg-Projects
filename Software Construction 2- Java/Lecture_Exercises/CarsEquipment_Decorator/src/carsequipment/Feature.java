package carsequipment;

public abstract class Feature implements Component {
    private final Component BASIS;

    public Feature(Component toBeDecorated) {
        this.BASIS = toBeDecorated;
    }

    protected Component getBasis() {
        return BASIS;
    }
}