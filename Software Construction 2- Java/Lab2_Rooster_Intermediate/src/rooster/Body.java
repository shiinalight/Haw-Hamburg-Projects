package rooster;

import java.awt.Color;
import java.awt.Graphics;

public class Body {

    private final int baseWidth = 110, baseHeight = 80;
    private final int highlightWidth = 70, highlightHeight = 40;

    /**
     * Draws the body at (left, bottom).
     */
    public void drawAt(Graphics g, int left, int bottom) {
        // Main body
        g.setColor(new Color(204, 102, 0)); // brown-orange
        g.fillOval(left, bottom, baseWidth, baseHeight);

        // Highlight for detail
        g.setColor(new Color(255, 140, 0));
        g.fillOval(left + 15, bottom + 15, highlightWidth, highlightHeight);

        // Outline
        g.setColor(Color.BLACK);
        g.drawOval(left, bottom, baseWidth, baseHeight);
        g.drawOval(left + 15, bottom + 15, highlightWidth, highlightHeight);
    }
}
