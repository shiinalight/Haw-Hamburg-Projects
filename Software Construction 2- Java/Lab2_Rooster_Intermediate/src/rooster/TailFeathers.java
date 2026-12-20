package rooster;

import java.awt.Color;
import java.awt.Graphics;

public class TailFeathers {

    // Each arc defined by [dx, dy, width, height] offsets from anchor
    private final int[][] arcData = {
        {0, 0, 70, 70},
        {10, -10, 60, 60},
        {20, -20, 55, 55},
        {25, -22, 50, 50}
    };

    private final Color[] colors = {
        Color.BLUE, Color.GREEN, Color.CYAN, Color.MAGENTA
    };

    /**
     * Draws tail feathers at (left, bottom).
     */
    public void drawAt(Graphics g, int left, int bottom) {
        for (int i = 0; i < arcData.length; i++) {
            g.setColor(colors[i % colors.length]);
            g.drawArc(left + arcData[i][0], bottom + arcData[i][1], arcData[i][2], arcData[i][3], 0, 180);
        }
    }
}
