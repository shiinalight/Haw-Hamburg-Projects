package drawingTool;

import java.awt.Color;
import java.awt.Graphics;

public class Eye {
    private int whiteX = 450, whiteY = 185, whiteWidth = 12, whiteHeight = 12;
    private int pupilX = 454, pupilY = 189, pupilWidth = 5, pupilHeight = 5;

    public void draw(Graphics g) {
        g.setColor(Color.white);
        g.fillOval(whiteX, whiteY, whiteWidth, whiteHeight);

        g.setColor(Color.black);
        g.fillOval(pupilX, pupilY, pupilWidth, pupilHeight);
    }
}