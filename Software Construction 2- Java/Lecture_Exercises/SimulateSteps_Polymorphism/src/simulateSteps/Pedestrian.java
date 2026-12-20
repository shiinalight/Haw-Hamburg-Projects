package simulateSteps;

import java.awt.Point;

public class Pedestrian extends Movable {
    public Pedestrian(Point position) {
        super(position);
    }

    @Override
    public int moveWithinASecond() {
        return 2;
    }
}
