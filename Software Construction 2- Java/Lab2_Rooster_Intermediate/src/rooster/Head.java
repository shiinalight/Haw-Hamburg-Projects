package rooster;

import java.awt.Color;
import java.awt.Graphics;

public class Head {
    private final int width = 40, height = 40;

    /**
     * Draws the head at (left, bottom).
     */
    public void drawAt(Graphics g, int left, int bottom) {
        g.setColor(new Color(204, 102, 0));
        g.fillOval(left, bottom, width, height);
        g.setColor(Color.BLACK);
        g.drawOval(left, bottom, width, height);
    }
}
