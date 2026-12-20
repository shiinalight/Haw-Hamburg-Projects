package carsequipment;

public class Navi extends Feature {
    public Navi(Component toBeDecorated) {
        super(toBeDecorated);
    }

    @Override
    public String description() {
        return getBasis().description() + " with Navigation";
    }

    @Override
    public int getPrice() {
        return getBasis().getPrice() + 250;
    }
}