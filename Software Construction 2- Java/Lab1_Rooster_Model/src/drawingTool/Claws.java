package drawingTool;

import java.awt.Graphics;

public class Claws {

    // Each line defined as [x1, y1, x2, y2]
    private int[][] lines = {
        {340, 350, 330, 360},
        {340, 350, 345, 365},
        {340, 350, 350, 360},
        {370, 350, 360, 360},
        {370, 350, 375, 365},
        {370, 350, 380, 360}
    };

    public void draw(Graphics g) {
        for (int[] line : lines) {
            g.drawLine(line[0], line[1], line[2], line[3]);
        }
    }
}

