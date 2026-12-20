package simulateSteps;
import java.awt.Point;

public abstract class Movable {
    private Point position;

    public Movable(Point position) {
    	this.position = new Point(position); // makes a copy
    }

    public void moveTo(Point destination) {
        int stepCount = 0;
        while (position.x <= destination.x) {
            position.x += moveWithinASecond();
            stepCount++;
        }
        System.out.println("Number of steps required " + stepCount);
    }

    public abstract int moveWithinASecond();
}
