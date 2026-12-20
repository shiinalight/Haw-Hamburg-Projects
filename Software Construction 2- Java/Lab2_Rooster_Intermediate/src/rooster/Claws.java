package rooster;

import java.awt.Color;
import java.awt.Graphics;

public class Claws {

    // Each claw is drawn relative to the anchor (left, bottom)
    private final int[][] lines = {
        {0, 0, -10, 10},
        {0, 0, 5, 15},
        {0, 0, 10, 10}
    };

    /**
     * Draws three claws for one foot, anchored at (left, bottom).
     */
    public void drawAt(Graphics g, int left, int bottom) {
        g.setColor(new Color(255, 204, 102)); // light yellow-orange
        for (int[] line : lines) {
            g.drawLine(left, bottom, left + line[2], bottom + line[3]);
        }
    }
}
