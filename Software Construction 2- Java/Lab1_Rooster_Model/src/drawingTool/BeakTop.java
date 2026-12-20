package drawingTool;

import java.awt.Graphics;

public class BeakTop {

    // Private fields to store triangle coordinates
    private int[] xPoints = {470, 495, 470};
    private int[] yPoints = {190, 180, 170};
    private final int numPoints = 3;

    public void draw(Graphics g) {
        g.fillPolygon(xPoints, yPoints, numPoints);
    }
}
