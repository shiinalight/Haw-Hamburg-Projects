package rooster;

import java.awt.Color;
import java.awt.Graphics;

public class Comb {
    // Relative oval offsets from the anchor (left, bottom)
    private final int[][] ovals = {
        {0, 10},    // first bump
        {10, 4},    // second bump
        {22, 12}    // third bump
    };
    private final int width = 13;
    private final int height = 15;

    /**
     * Draws the comb at (left, bottom).
     */
    public void drawAt(Graphics g, int left, int bottom) {
        g.setColor(Color.RED);
        for (int[] pos : ovals) {
            g.fillOval(left + pos[0], bottom + pos[1], width, height);
            g.setColor(Color.BLACK);
            g.drawOval(left + pos[0], bottom + pos[1], width, height);
            g.setColor(Color.RED);
        }
    }
}
