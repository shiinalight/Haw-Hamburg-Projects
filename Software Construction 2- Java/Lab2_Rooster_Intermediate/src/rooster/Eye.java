package rooster;

import java.awt.Color;
import java.awt.Graphics;

public class Eye {
    // Relative positions from anchor (left, bottom)
    private final int whiteOffsetX = 0, whiteOffsetY = 0, whiteWidth = 12, whiteHeight = 12;
    private final int pupilOffsetX = 4, pupilOffsetY = 4, pupilWidth = 5, pupilHeight = 5;

    /**
     * Draws the eye at (left, bottom).
     */
    public void drawAt(Graphics g, int left, int bottom) {
        // Draw the white of the eye
        g.setColor(Color.WHITE);
        g.fillOval(left + whiteOffsetX, bottom + whiteOffsetY, whiteWidth, whiteHeight);

        // Draw the pupil
        g.setColor(Color.BLACK);
        g.fillOval(left + pupilOffsetX, bottom + pupilOffsetY, pupilWidth, pupilHeight);
    }
}
