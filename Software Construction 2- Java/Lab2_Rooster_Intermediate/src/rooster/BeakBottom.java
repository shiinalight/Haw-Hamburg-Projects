package rooster;

import java.awt.Color;
import java.awt.Graphics;

public class BeakBottom {

    // Relative triangle point coordinates (to anchor point)
    private final int[] xOffsets = {0, 25, 0};
    private final int[] yOffsets = {0, 10, 20};
    private final int numPoints = 3;

    /**
     * Draws the bottom part of the beak at (left, bottom).
     */
    public void drawAt(Graphics g, int left, int bottom) {
        int[] xPoints = new int[numPoints];
        int[] yPoints = new int[numPoints];
        for (int i = 0; i < numPoints; i++) {
            xPoints[i] = left + xOffsets[i];
            yPoints[i] = bottom + yOffsets[i];
        }

        g.setColor(Color.ORANGE);
        g.fillPolygon(xPoints, yPoints, numPoints);
        g.setColor(Color.BLACK);
        g.drawPolygon(xPoints, yPoints, numPoints);
    }
}
