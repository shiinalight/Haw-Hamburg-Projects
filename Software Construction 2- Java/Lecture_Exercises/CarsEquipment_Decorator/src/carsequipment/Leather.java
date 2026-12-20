package carsequipment;

public class Leather extends Feature {
    public Leather(Component toBeDecorated) {
        super(toBeDecorated);
    }

    @Override
    public String description() {
        return getBasis().description() + " with leather seats";
    }

    @Override
    public int getPrice() {
        return getBasis().getPrice() + 7000;
    }
}