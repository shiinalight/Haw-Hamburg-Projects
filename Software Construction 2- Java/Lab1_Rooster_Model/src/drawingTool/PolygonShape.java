package drawingTool;

import java.awt.Graphics;
import java.awt.Polygon;

public class PolygonShape {

    public void draw(Graphics pen) {
        // Coordinates for a simple pentagon
        int[] xPoints = {150, 200, 180, 120, 100};
        int[] yPoints = {100, 140, 200, 200, 140};
        int nPoints = 5;

        Polygon pentagon = new Polygon(xPoints, yPoints, nPoints);
        pen.drawPolygon(pentagon);
    }
}
