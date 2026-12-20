package carsequipment;

public class AirCon extends Feature {
    public AirCon(Component toBeDecorated) {
        super(toBeDecorated);
    }

    @Override
    public String description() {
        return getBasis().description() + " with Air Conditioning";
    }

    @Override
    public int getPrice() {
        return getBasis().getPrice() + 500;
    }
}