package simulateSteps;

import java.awt.Point;

public class Dog extends Movable {
    public Dog(Point position) {
        super(position);
    }

    @Override
    public int moveWithinASecond() {
        return 6;
    }
}
