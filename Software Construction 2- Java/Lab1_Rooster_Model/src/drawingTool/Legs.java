package drawingTool;

import java.awt.Color;
import java.awt.Graphics;

public class Legs {

    private int[][] legRects = {
        {340, 310, 10, 40},
        {370, 310, 10, 40}
    };

    private Color legColor = new Color(255, 204, 0); // yellow

    private Claws claws; // ← New: Claws as sub-part

    public Legs() {
        claws = new Claws(); // ← Initialize claws
    }

    public void draw(Graphics g) {
        g.setColor(legColor);
        for (int[] rect : legRects) {
            g.fillRect(rect[0], rect[1], rect[2], rect[3]);
        }

        claws.draw(g); // ← Draw claws as part of the legs
    }
}
