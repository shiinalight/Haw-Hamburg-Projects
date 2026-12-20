package drawingTool;

import java.awt.Color;
import java.awt.Graphics;

public class Comb {
    private int[][] ovals = {
        {430, 140}, {440, 135}, {450, 140}
    };
    private int width = 20;
    private int height = 20;

    public void draw(Graphics g) {
        g.setColor(Color.red);
        for (int[] pos : ovals) {
            g.fillOval(pos[0], pos[1], width, height);
        }
    }
}