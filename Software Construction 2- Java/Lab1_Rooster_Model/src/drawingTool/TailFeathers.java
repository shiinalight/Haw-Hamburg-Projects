package drawingTool;

import java.awt.Color;
import java.awt.Graphics;

public class TailFeathers {

    private int[][] arcData = {
        {230, 180, 100, 100},
        {240, 160, 100, 100},
        {250, 140, 100, 100},
        {260, 120, 100, 100}
    };

    private Color[] colors = {
        Color.blue, Color.green, Color.cyan, Color.magenta
    };

    public void draw(Graphics g) {
        for (int i = 0; i < arcData.length; i++) {
            g.setColor(colors[i]);
            g.drawArc(arcData[i][0], arcData[i][1], arcData[i][2], arcData[i][3], 0, 180);
        }
    }
}
