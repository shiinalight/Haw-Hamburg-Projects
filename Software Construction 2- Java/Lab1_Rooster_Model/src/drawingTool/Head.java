package drawingTool;

import java.awt.Color;
import java.awt.Graphics;

public class Head {

    // Head position and size
    private int x = 420;
    private int y = 170;
    private int width = 60;
    private int height = 60;

    // Sub-parts
    private Eye eye;
    private BeakBottom bottomBeak;
    private BeakTop topBeak;
    private Comb comb;

    public Head() {
        eye = new Eye();
        bottomBeak = new BeakBottom();
        topBeak = new BeakTop();
        comb = new Comb();
    }

    public void draw(Graphics g) {
        // Draw head
        g.setColor(new Color(204, 102, 0));
        g.fillOval(x, y, width, height);
        
        // Draw comb
        comb.draw(g);

        // Draw sub-parts
        eye.draw(g);
        g.setColor(Color.orange); // Color already set in bottomBeak, but here for safety
        bottomBeak.draw(g);
        topBeak.draw(g);
    }
}
