package drawingTool;

import java.awt.Color;
import java.awt.Graphics;

public class Wing {

    private int x = 340;
    private int y = 220;
    private int width = 80;
    private int height = 70;

    private Color wingColor = new Color(160, 82, 45); // darker wing

    public void draw(Graphics g) {
        g.setColor(wingColor);
        g.fillOval(x, y, width, height);
    }
}
