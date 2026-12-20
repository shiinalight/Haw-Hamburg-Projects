package drawingTool;

import java.awt.Color;
import java.awt.Graphics;

public class BeakBottom {

    // Encapsulated triangle point coordinates
    private int[] xPoints = {470, 495, 470};
    private int[] yPoints = {190, 200, 210};
    private final int numPoints = 3;

    public void draw(Graphics g) {
        g.setColor(Color.orange);
        g.fillPolygon(xPoints, yPoints, numPoints);
    }
}
