package rooster;

import java.awt.Color;
import java.awt.Graphics;

public class Leg {
    private final int width = 8;
    private final int height = 35;
    private final Color color = new Color(255, 204, 102);

    /**
     * Draws a leg at (left, bottom).
     */
    public void drawAt(Graphics g, int left, int bottom) {
        g.setColor(color);
        g.fillRect(left, bottom, width, height);
        g.setColor(Color.BLACK);
        g.drawRect(left, bottom, width, height);
    }
}
