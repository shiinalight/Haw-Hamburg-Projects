package rooster;

import java.awt.Color;
import java.awt.Graphics;

public class Wing {

    private final int width = 60;
    private final int height = 50;
    private final Color wingColor = new Color(160, 82, 45); // darker wing

    /**
     * Draws the wing at (left, bottom).
     */
    public void drawAt(Graphics g, int left, int bottom) {
        g.setColor(wingColor);
        g.fillOval(left, bottom, width, height);
        g.setColor(Color.BLACK);
        g.drawOval(left, bottom, width, height);
    }
}
