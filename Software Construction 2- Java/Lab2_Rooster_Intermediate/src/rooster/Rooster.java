package rooster;

import teachingJavaByDrawing.LocatedRectangle;
import java.awt.Point;
import java.awt.Graphics;

public class Rooster implements LocatedRectangle {
    // Sub-parts
    private final Head head = new Head();
    private final Body body = new Body();
    private final Wing wing = new Wing();
    private final TailFeathers tail = new TailFeathers();
    private final Leg leg1 = new Leg();
    private final Leg leg2 = new Leg();
    private final Claws claw1 = new Claws();
    private final Claws claw2 = new Claws();
    private final BeakTop beakTop = new BeakTop();
    private final BeakBottom beakBottom = new BeakBottom();
    private final Comb comb = new Comb();
    private final Eye eye = new Eye();

    // Keep track of the last drawing position
    private Point position = new Point(0, 0);

    // Rooster's bounding box size (change as needed for your design)
    private static final int ROOSTER_WIDTH = 160;
    private static final int ROOSTER_HEIGHT = 180;

    @Override
    public Point address() {
        return position;
    }

    @Override
    public int width() {
        return ROOSTER_WIDTH;
    }

    @Override
    public int height() {
        return ROOSTER_HEIGHT;
    }

    // Default draw() method required by LocatedRectangle
    // Will draw at the last known position (may not show up unless you store Graphics)
    @Override
    public void draw() {
        // If you use this, you may want to store the last Graphics object or call drawAt from elsewhere
        // Typically, in Java GUI, you'll always use drawAt(Graphics, int, int)
        // so you can leave this empty or throw UnsupportedOperationException if not used.
        throw new UnsupportedOperationException("Use drawAt(Graphics, int, int) instead.");
    }

    /**
     * Draws the rooster at a specific location and updates position for LocatedRectangle interface.
     */
    public void drawAt(Graphics g, int left, int bottom) {
        // Store the position for the interface methods
        position = new Point(left, bottom);

        // Body is main anchor
        body.drawAt(g, left + 80, bottom + 60);

        // Tail feathers
        tail.drawAt(g, left + 40, bottom + 45);

        // Wing
        wing.drawAt(g, left + 105, bottom + 85);

        // Head
        head.drawAt(g, left + 180, bottom + 40);

        // Comb
        comb.drawAt(g, left + 192, bottom + 28);

        // Eye
        eye.drawAt(g, left + 208, bottom + 58);

        // Beak (top/bottom)
        beakTop.drawAt(g, left + 218, bottom + 61);
        beakBottom.drawAt(g, left + 218, bottom + 69);

        // Legs
        leg1.drawAt(g, left + 110, bottom + 135);
        leg2.drawAt(g, left + 150, bottom + 135);

        // Claws
        claw1.drawAt(g, left + 113, bottom + 168);
        claw2.drawAt(g, left + 153, bottom + 168);
    }
}
